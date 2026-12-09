package eu.joel_rollny.user_service.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * A user's address as returned to clients. To change an address, send an {@link UpdateAddressDTO}.
 *
 * @param id      the Address database primary key. It is the identifier used by
 *                {@code GET /api/v1/addresses/{address_id}}, and {@code UpdateAddressDTO.id} refers to it when
 *                updating. It is not a user id.
 * @param userId  the auth-service user id of the owner (the "sub" claim of the access token). Use this one to
 *                refer to the user.
 * @param street  street and number
 * @param zipCode postal code
 * @param city    city
 * @param country country
 */
public record AddressDTO(
        @Positive long id,
        @Positive long userId,
        @Size(max = 200) String street,
        @Size(max = 20) String zipCode,
        @Size(max = 100) String city,
        @Size(max = 100) String country
) {
}
