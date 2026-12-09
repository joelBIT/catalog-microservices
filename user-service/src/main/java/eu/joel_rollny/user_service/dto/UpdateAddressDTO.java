package eu.joel_rollny.user_service.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * The fields a user may change in their own address, sent with {@code PUT /api/v1/addresses}.
 *
 * @param id      the Address database primary key (the same value as {@code AddressDTO.id}). It selects the
 *                address to update. It is not a user id. The service checks that the stored owner of this
 *                address matches the caller's token, so a user can only update their own address.
 * @param street  street and number
 * @param zipCode postal code
 * @param city    city
 * @param country country
 */
public record UpdateAddressDTO(
        @Positive long id,
        @Size(max = 200) String street,
        @Size(max = 20) String zipCode,
        @Size(max = 100) String city,
        @Size(max = 100) String country
) {
}