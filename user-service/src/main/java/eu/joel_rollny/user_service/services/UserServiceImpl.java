package eu.joel_rollny.user_service.services;

import eu.joel_rollny.user_service.domain.User;
import eu.joel_rollny.user_service.dto.AddressDTO;
import eu.joel_rollny.user_service.dto.ProfileDTO;
import eu.joel_rollny.user_service.dto.UserDTO;
import eu.joel_rollny.user_service.dto.UserListDTO;
import eu.joel_rollny.user_service.exceptions.NotFoundException;
import eu.joel_rollny.user_service.mappers.UserMapper;
import eu.joel_rollny.user_service.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Override
    public UserDTO getUserById(long userId) {
        UserDTO userDTO = userRepository.findDetailedByUserId(userId)
                .map(userMapper::map)
                .orElseThrow(() -> {
                    logger.error("User with id: {} not found", userId);
                    return new NotFoundException("No user found for user id " + userId);
                });

        logger.info("Successfully fetched user with id: {}", userId);
        return userDTO;
    }

    @Override
    public UserListDTO getUsers(int pageNumber, int pageSize) {
        Page<User> page = userRepository.findAll(PageRequest.of(pageNumber, pageSize, Sort.by("id")));

        logger.info("Successfully fetched all user for page number {} and page size {}", pageNumber, pageSize);
        return new UserListDTO(
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getContent().stream().map(userMapper::map).toList());
    }

    @Override
    public AddressDTO getAddressByUserId(long userId) {
        AddressDTO addressDTO = userRepository.findDetailedByUserId(userId)
                .map(user -> userMapper.map(user.getAddress()))
                .orElseThrow(() -> {
                    logger.error("Address for user with id: {} not found", userId);
                    return new NotFoundException("No address found for user id " + userId);
                });

        logger.info("Successfully fetched address for user with id: {}", userId);
        return addressDTO;
    }

    @Override
    public ProfileDTO getProfileByUserId(long userId) {
        ProfileDTO profileDTO = userRepository.findDetailedByUserId(userId)
                .map(user -> userMapper.map(user.getProfile()))
                .orElseThrow(() -> {
                    logger.error("Profile for user with id: {} not found", userId);
                    return new NotFoundException("No profile found for user id " + userId);
                });

        logger.info("Successfully fetched profile for user with id: {}", userId);
        return profileDTO;
    }
}
