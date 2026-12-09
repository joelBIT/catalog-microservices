package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.dto.AddressDTO;
import eu.joel_rollny.user_service.dto.UpdateAddressDTO;

public interface AddressService {
    AddressDTO getAddressById(long addressId);
    AddressDTO updateAddress(UpdateAddressDTO updatedAddress, long userId);
}
