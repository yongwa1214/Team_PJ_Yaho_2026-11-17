package com.example.yaho.application.user;

import com.example.yaho.application.user.model.*;
import com.example.yaho.configuration.constants.ConstJwt;
import com.example.yaho.configuration.enumCode.model.user.EnumLoginType;
import com.example.yaho.configuration.enumCode.model.user.EnumUserMessage;
import com.example.yaho.configuration.exception.BusinessException;
import com.example.yaho.configuration.exception.ErrorCode;
import com.example.yaho.entity.user.Users;
import com.example.yaho.configuration.jwt.JwtProvider;
import com.example.yaho.configuration.jwt.JwtUserDetails;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@AllArgsConstructor
public class UserService {
    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final ConstJwt constJwt;

    public void updatePassword(Long userId, UpdatePasswordRequestDto requestDto) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        if (!requestDto.getNewPassword().equals(requestDto.getConfirmNewPassword())){
            throw new IllegalArgumentException("새 비밀번호와 새 비밀번호 확인이 일치하지 않습니다.");
        }
        if (!passwordEncoder.matches(requestDto.getCurrentPassword(), user.getPassword())){
            throw new IllegalArgumentException("기존 비밀번호가 일치하지 않습니다.");
        }
        if (passwordEncoder.matches(requestDto.getNewPassword(), user.getPassword())){
            throw new IllegalArgumentException("기존 비밀번호와 동일하게 변경할 수 없습니다.");
        }

        user.setPassword(passwordEncoder.encode(requestDto.getNewPassword()));
        userRepository.save(user);
    }

    public void updateMyPage(Long userId, UpdateMyPageRequestDto requestDto) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));

        if (userMapper.existsByPhoneAndUserIdNot(requestDto.getPhone(), userId) > 0) {
            throw new IllegalArgumentException(EnumUserMessage.PHONE_ALREADY_IN_USE.getValue());
        }

        user.setName(requestDto.getName());
        user.setPhone(requestDto.getPhone());
        userRepository.save(user);
    }

    @Transactional
    public void addAddress(Long userId, UserAddressRequestDto requestDto) {
        String addressName = normalizeAddressName(requestDto.getAddressName());
        verifyAddressNameNotDuplicated(userId, addressName, null);
        if (requestDto.isDefault()) {
            userMapper.resetDefaultAddress(userId);
        }
        userMapper.insertUserAddress(new InsertUserAddressRequestDto(
                userId,
                requestDto.getPostcode(),
                requestDto.getAddress(),
                requestDto.getAddressDetail(),
                requestDto.isDefault(),
                addressName
        ));
    }

    public List<UserAddressResponseDto> getAddresses(Long userId) {
        return userMapper.findUserAddressesByUserId(userId);
    }

    @Transactional
    public void updateAddress(Long userId, Long addressId, UserAddressRequestDto requestDto) {
        requireOwnedAddress(userId, addressId);
        String addressName = normalizeAddressName(requestDto.getAddressName());
        verifyAddressNameNotDuplicated(userId, addressName, addressId);
        if (requestDto.isDefault()) {
            userMapper.resetDefaultAddress(userId);
        }
        userMapper.updateUserAddress(
                addressId,
                userId,
                requestDto.getPostcode(),
                requestDto.getAddress(),
                requestDto.getAddressDetail(),
                requestDto.isDefault()
        );
    }

    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        UserAddressResponseDto address = requireOwnedAddress(userId, addressId);
        userMapper.deleteUserAddress(addressId, userId);
        if (address.isDefaultAddress()) {
            Long mostRecentlyUsedAddressId = userMapper.findMostRecentlyUsedAddressId(userId);
            if (mostRecentlyUsedAddressId != null) {
                userMapper.setDefaultAddress(mostRecentlyUsedAddressId, userId);
            }
        }
    }

    // 빈 문자열은 unique 제약에 걸리지 않도록 null로 저장한다
    private String normalizeAddressName(String addressName) {
        if (addressName == null || addressName.isBlank()) {
            return null;
        }
        return addressName.strip();
    }

    private void verifyAddressNameNotDuplicated(Long userId, String addressName, Long excludedAddressId) {
        if (addressName == null) {
            return;
        }
        boolean duplicated = userMapper.findUserAddressesByUserId(userId).stream()
                .anyMatch(saved -> addressName.equals(saved.getAddressName())
                        && !saved.getAddressId().equals(excludedAddressId));
        if (duplicated) {
            throw new BusinessException(ErrorCode.ADDRESS_NAME_DUPLICATED);
        }
    }

    private UserAddressResponseDto requireOwnedAddress(Long userId, Long addressId) {
        UserAddressResponseDto address = userMapper.findUserAddress(addressId, userId);
        if (address == null) {
            throw new IllegalArgumentException("해당 주소가 존재하지 않습니다.");
        }
        return address;
    }

    public void logout(HttpServletResponse response){
        Cookie expiredAccessCookie = new Cookie(constJwt.getAccessTokenCookieName(), "");
        expiredAccessCookie.setPath(constJwt.getAccessTokenCookiePath());
        expiredAccessCookie.setMaxAge(0);
        expiredAccessCookie.setHttpOnly(true);

        Cookie expiredRefreshCookie = new Cookie(constJwt.getRefreshTokenCookieName(), "");
        expiredRefreshCookie.setPath(constJwt.getRefreshTokenCookiePath());
        expiredRefreshCookie.setMaxAge(0);
        expiredRefreshCookie.setHttpOnly(true);

        response.addCookie(expiredAccessCookie);
        response.addCookie(expiredRefreshCookie);
    }

    public void reissue(HttpServletRequest request, HttpServletResponse response){
        String refreshToken = extractRefreshToken(request);

        if (refreshToken == null || !jwtProvider.validateToken(refreshToken)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "유효하지 않은 리프레시 토큰입니다.");
        }

        JwtUserDetails userDetails = jwtProvider.getUserDetails(refreshToken);
        String newAccessToken = jwtProvider.createAccessToken(userDetails);
        Cookie accessTokenCookie = jwtProvider.createAccessTokenCookie(newAccessToken);
        response.addCookie(accessTokenCookie);
    }

    private String extractRefreshToken(HttpServletRequest request){
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (constJwt.getRefreshTokenCookieName().equals(cookie.getName())){
                return cookie.getValue();
            }
        }
        return null;
    }

    public String checkEmailDuplication(String email) {
        return userMapper.existsByEmail(email) > 0 ? "중복" : "사용가능";
    }

    // 기존 login(...) 메서드는 그대로 유지



    public AccountResponseDto getMyInfo(Long userId){
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 사용자입니다."));
        return AccountResponseDto.from(user);
    }

    public void signup(SignupRequestDto requestDto){
        if (userRepository.findByEmail(requestDto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("이미 가입된 이메일입니다");
        }

//        String rawRole = requestDto.getRole().trim();
//        EnumUserRole role;
//        if ("사장".equals(rawRole)||"OWNE".equalsIgnoreCase(rawRole)){
//            role = EnumUserRole.OWNER;
//        } else if ("유저".equals(rawRole)||"USER".equalsIgnoreCase(rawRole)) {
//            role = EnumUserRole.USER;
//        }else {
//            throw new IllegalArgumentException("유효하지 않은 역할입니다: " + requestDto.getRole());
//        }

        Users user = Users.builder()
                .role(requestDto.getRole())// TODO: 프론트에서는 사장/유저로 넘어옴
                .name(requestDto.getName())
                .email(requestDto.getEmail())
                .password(passwordEncoder.encode(requestDto.getPassword()))
                .phone(requestDto.getPhone())
                .point(0)
                .status(true)
                .loginType(EnumLoginType.LOCAL)
                .build();
        //accountMapper.insertUser(user);
        userRepository.save(user);
    }

    public LoginResponseDto login(LoginRequestDto requestDto, HttpServletResponse response) {
        Users user = userRepository.findByEmail(requestDto.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 이메일입니다."));
        JwtUserDetails jwtUserDetails = new JwtUserDetails(user.getUserId(), user.getRole());

        if (Boolean.FALSE.equals(user.getStatus())) {
            throw new IllegalStateException("비활성화된 계정입니다.");
        }

        if (!passwordEncoder.matches(requestDto.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }

        String subject = String.valueOf(user.getUserId());
        String accessToken = jwtProvider.createAccessToken(jwtUserDetails);
        String refreshToken = jwtProvider.createRefreshToken(jwtUserDetails);

        response.addCookie(jwtProvider.createAccessTokenCookie(accessToken));
        response.addCookie(jwtProvider.createRefreshTokenCookie(refreshToken));

        return new LoginResponseDto(
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }

}
