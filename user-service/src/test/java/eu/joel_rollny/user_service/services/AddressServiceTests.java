package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.domain.Address;
import eu.joel_rollny.user_service.dto.AddressDTO;
import eu.joel_rollny.user_service.dto.UpdateAddressDTO;
import eu.joel_rollny.user_service.mappers.UserMapper;
import eu.joel_rollny.user_service.repositories.AddressRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AddressServiceTests {

    @Mock
    private AddressRepository addressRepository;

    @InjectMocks
    private AddressServiceImpl addressService;

    private final UserMapper userMapper = new UserMapper();
    private final Address address = new Address();
    private final UpdateAddressDTO updateAddressDTO = new UpdateAddressDTO(4L, "Mean streets", "123 45", "Cologne", "Germany");

    @BeforeEach
    public void setup() {
        addressService = new AddressServiceImpl(addressRepository, userMapper);

        address.setUserId(39L);
        address.setId(4L);
        address.setCity("Oslo");
        address.setCountry("Norway");
        address.setStreet("Karlruhe street 4");
        address.setZipCode("38427");
    }

    @Test
    public void shouldGetAddressDTOById() {
        when(addressRepository.findById(address.getId())).thenReturn(Optional.of(address));

        AddressDTO result = addressService.getAddressById(address.getId());

        assertEquals(address.getId(), result.id());
        verify(addressRepository, times(1)).findById(address.getId());
    }

    @Test
    public void shouldReturnUpdatedAddress() {
        when(addressRepository.save(any(Address.class))).thenReturn(address);
        when(addressRepository.findById(eq(address.getId()))).thenReturn(Optional.of(address));

        AddressDTO result = addressService.updateAddress(updateAddressDTO, address.getUserId());

        assertNotNull(result);
        verify(addressRepository, times(1)).save(any(Address.class));
    }
}
