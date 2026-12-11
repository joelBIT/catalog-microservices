package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.domain.Address;
import eu.joel_rollny.user_service.domain.Profile;
import eu.joel_rollny.user_service.domain.User;
import eu.joel_rollny.user_service.dto.AddressDTO;
import eu.joel_rollny.user_service.dto.ProfileDTO;
import eu.joel_rollny.user_service.dto.UserDTO;
import eu.joel_rollny.user_service.dto.UserListDTO;
import eu.joel_rollny.user_service.exceptions.GlobalExceptionHandler;
import eu.joel_rollny.user_service.mappers.UserMapper;
import eu.joel_rollny.user_service.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTests {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private final UserMapper userMapper = new UserMapper();
    private final User user = new User();
    private final Profile profile = new Profile();
    private final Address address = new Address();

    @BeforeEach
    public void setup() {
        userService = new UserServiceImpl(userRepository, userMapper);

        user.setId(109L);
        user.setUserId(567L);
        user.setEmail("test@gmail.com");
        user.setUsername("Tester");
        user.setRole("Admin");

        profile.setBio("Long long bio");
        profile.setBirthDate(LocalDate.now());
        profile.setId(3L);
        profile.setUserId(user.getUserId());
        profile.setFirstName("Karl");
        profile.setLastName("Kurtz");
        profile.setPhone("+08429384");
        profile.setImageUri("http://nodomain/Profileimage.jpg");
        user.setProfile(profile);

        address.setUserId(user.getUserId());
        address.setId(4L);
        address.setCity("Oslo");
        address.setCountry("Norway");
        address.setStreet("Karlruhe street 4");
        address.setZipCode("38427");
        user.setAddress(address);
    }

    @Test
    public void shouldGetUserDTOById() {
        when(userRepository.findDetailedByUserId(user.getId())).thenReturn(Optional.of(user));

        UserDTO result = userService.getUserById(user.getId());

        assertEquals(user.getId(), result.id());
        verify(userRepository, times(1)).findDetailedByUserId(user.getId());
    }

    @Test
    public void shouldReturnAllUsersForPageAndSize() {
        Page<User> page = mock(Page.class);
        when(userRepository.findAll(any(Pageable.class))).thenReturn(page);

        UserListDTO result = userService.getUsers(1, 5);

        assertNotNull(result);
        verify(userRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    public void shouldGetAddressDTOByUserId() {
        when(userRepository.findDetailedByUserId(user.getUserId())).thenReturn(Optional.of(user));

        AddressDTO result = userService.getAddressByUserId(user.getUserId());

        assertEquals(user.getAddress().getId(), result.id());
        verify(userRepository, times(1)).findDetailedByUserId(user.getUserId());
    }

    @Test
    public void shouldGetProfileDTOByUserId() {
        when(userRepository.findDetailedByUserId(user.getUserId())).thenReturn(Optional.of(user));

        ProfileDTO result = userService.getProfileByUserId(user.getUserId());

        assertEquals(user.getProfile().getId(), result.id());
        verify(userRepository, times(1)).findDetailedByUserId(user.getUserId());
    }

    @Test
    void validationErrorsBecomeAProblemDetailWithAnErrorsMap() throws Exception {
        BeanPropertyBindingResult result = new BeanPropertyBindingResult(new Object(), "dto");
        result.addError(new FieldError("dto", "rating", "must be greater than 0"));
        result.addError(new FieldError("dto", "rating", "must be less than or equal to 5"));
        result.addError(new FieldError("dto", "heading", "must not be blank"));
        MethodParameter parameter = new MethodParameter(Object.class.getMethod("equals", Object.class), 0);

        ProblemDetail problem = new GlobalExceptionHandler()
                .handleMethodArgumentNotValidException(new MethodArgumentNotValidException(parameter, result));

        assertEquals(400, problem.getStatus());
        assertEquals("Invalid request body", problem.getDetail());
        Map<?, ?> errors = (Map<?, ?>) problem.getProperties().get("errors");
        assertEquals("must be greater than 0; must be less than or equal to 5", errors.get("rating"));
        assertEquals("must not be blank", errors.get("heading"));
    }
}
