package eu.joel_rollny.user_service.controllers;

import eu.joel_rollny.user_service.dto.AddressDTO;
import eu.joel_rollny.user_service.services.AddressService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static eu.joel_rollny.user_service.utils.ServiceUtils.ADDRESSES_ENDPOINT;

/**
 * There is no POST mapping for creating an address since an address is created automatically by listening
 * for a USER_CREATED_EVENT. A USER_CREATED_EVENT is published by the AuthService when a new user register.
 */
@RestController
@Validated
@RequestMapping(ADDRESSES_ENDPOINT)
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @GetMapping("/{address_id}")
    public AddressDTO getAddress(@PathVariable("address_id") Long id) {
        return addressService.getAddressById(id);
    }

    @PutMapping
    public AddressDTO updateAddress(@RequestBody @Valid AddressDTO address) {
        return addressService.updateAddress(address);
    }
}
