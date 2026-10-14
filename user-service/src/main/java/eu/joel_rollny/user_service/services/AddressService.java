package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.dto.AddressDTO;
import org.apache.coyote.BadRequestException;

public interface AddressService {
    AddressDTO getAddressById(long addressId);
    AddressDTO updateAddress(AddressDTO updatedAddress, String userId) throws BadRequestException;
}
