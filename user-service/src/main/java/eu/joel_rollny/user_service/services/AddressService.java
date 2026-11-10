package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.dto.AddressDTO;

public interface AddressService {
    AddressDTO getAddressById(long addressId);
    AddressDTO updateAddress(AddressDTO updatedAddress, long userId);
}
