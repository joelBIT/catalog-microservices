package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.domain.Address;
import eu.joel_rollny.user_service.dto.AddressDTO;
import eu.joel_rollny.user_service.exceptions.NotFoundException;
import eu.joel_rollny.user_service.mappers.UserMapper;
import eu.joel_rollny.user_service.repositories.AddressRepository;
import org.apache.coyote.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Addresses cannot be deleted by themselves due to being tied to a user. A user always has an address and a profile,
 * even if they are empty. A user must be deleted in order to have the address and profile deleted in a cascade.
 */
@Service
public class AddressServiceImpl implements AddressService {
    private final AddressRepository addressRepository;
    private final UserMapper userMapper;
    private static final Logger logger = LoggerFactory.getLogger(AddressServiceImpl.class);

    public AddressServiceImpl(AddressRepository addressRepository, UserMapper userMapper) {
        this.addressRepository = addressRepository;
        this.userMapper = userMapper;
    }

    @Override
    public AddressDTO getAddressById(long addressId) {
        AddressDTO addressDTO = addressRepository.findById(addressId)
                .map(userMapper::map)
                .orElseThrow(() -> {
                    logger.error("Address with id: {} not found", addressId);
                    return new NotFoundException("No address found for address id " + addressId);
                });

        logger.info("Successfully fetched address with id: {}", addressId);
        return addressDTO;
    }

    @Override
    public AddressDTO updateAddress(AddressDTO address, String userId) throws BadRequestException {
        Address foundAddress = addressRepository.findById(address.id())
                .orElseThrow(() -> {
                    logger.warn("Address with id {} not found when trying to update address", address.id());
                    return new NotFoundException("Address with id " + address.id() + " not found");
                });

        if (!userId.equalsIgnoreCase(String.valueOf(foundAddress.getUserId()))) {
            logger.warn("Address with id {} have userId {} when trying to update address for user with id {}", address.id(), foundAddress.getUserId(), userId);
            throw new BadRequestException("The address is not yours");
        }

        Address updatedAddress = addressRepository.save(updateAddress(foundAddress, address));
        logger.info("Updated address with id: {}", address.id());
        return userMapper.map(updatedAddress);
    }

    /**
     * Add the fields that a user is allowed to update in their address.
     */
    private Address updateAddress(Address foundAddress, AddressDTO address) {
        foundAddress.setCity(address.city());
        foundAddress.setCountry(address.country());
        foundAddress.setStreet(address.street());
        foundAddress.setZipCode(address.zipCode());

        return foundAddress;
    }
}
