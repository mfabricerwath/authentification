package com.inss.authentification.serviceimpl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.google.common.base.Strings;
import com.inss.authentification.constents.AuthConstents;
import com.inss.authentification.dao.UserDao;
import com.inss.authentification.jwt.CustomUserDetailsService;
import com.inss.authentification.jwt.JwtFilter;
import com.inss.authentification.jwt.JwtUtil;
import com.inss.authentification.pojo.User;
import com.inss.authentification.service.UserService;
import com.inss.authentification.utils.AuthUtils;
import com.inss.authentification.utils.EmailUtils;
import com.inss.authentification.wrapper.UserWrapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UserServiceImpl implements UserService {

	final UserDao userDao;

	final AuthenticationManager authenticationManager;

	final JwtUtil jwtUtil;

	final JwtFilter jwtFilter;

	final EmailUtils emailUtils;

	private final PasswordEncoder passwordEncoder;

	final CustomUserDetailsService customUserDetailsService;


	UserServiceImpl(UserDao userDao,AuthenticationManager authenticationManager, JwtUtil jwtUtil, JwtFilter jwtFilter, EmailUtils emailUtils, PasswordEncoder passwordEncoder, CustomUserDetailsService customUserDetailsService) {
		this.userDao = userDao;
		this.authenticationManager = authenticationManager;
		this.jwtUtil = jwtUtil;
		this.jwtFilter = jwtFilter;
		this.emailUtils = emailUtils;
		this.passwordEncoder = passwordEncoder;
		this.customUserDetailsService = customUserDetailsService;
	}

	@Override
	public ResponseEntity<String> signUp(Map<String, String> requestMap) {
		log.info("Inside signUp {}", requestMap);
		try {
			if (validateSignUp(requestMap)) {
				User user = userDao.findUserByEmail(requestMap.get("email"));
				if (Objects.isNull(user)) {
					userDao.save(getUserFromMap(requestMap));
					return AuthUtils.getResponseEntity("Successfully Registered", HttpStatus.OK);
				} else {
					return AuthUtils.getResponseEntity("Email already Exists", HttpStatus.BAD_REQUEST);
				}
			} else {
				return AuthUtils.getResponseEntity(AuthConstents.INVALID_DATA, HttpStatus.BAD_REQUEST);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return AuthUtils.getResponseEntity(AuthConstents.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	private boolean validateSignUp(Map<String, String> requestMap) {
		return requestMap.containsKey("name") && requestMap.containsKey("contactNumber")
				&& requestMap.containsKey("email") && requestMap.containsKey("password");
	}

	private User getUserFromMap(Map<String, String> requestMap) {
		User user = new User();
		user.setName(requestMap.get("name"));
		user.setEmail(requestMap.get("email"));
		user.setContactNumber(requestMap.get("contactNumber"));
		user.setPassword(passwordEncoder.encode(requestMap.get("password")));
		user.setRole("user");
		user.setStatus("false");
		return user;
	}

	@Override
	public ResponseEntity<String> login(Map<String, String> mapRequest) {
		log.info("Inside login");
		try {
			Authentication auth = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(mapRequest.get("email"), mapRequest.get("password")));

			if (auth.isAuthenticated()) {
				if (customUserDetailsService.getUserDetail().getStatus().equalsIgnoreCase("true")) {
					Map<String, Object> claims = new HashMap<>();
					claims.put("email", mapRequest.get("email"));
					claims.put("role", customUserDetailsService.getUserDetail().getRole());
					String token = jwtUtil.generateToken(claims, mapRequest.get("email"));
					return new ResponseEntity<String>("{\"token\":\"" + token+"\"}",HttpStatus.OK);
				} else {
					return new ResponseEntity<String>("{\"message\":\"" + " Wait for admin approval." + "\"}",
							HttpStatus.BAD_REQUEST);
				}
			} else {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
			}
		} catch (BadCredentialsException ex) {
			log.error("Bad credentials for user {}: {}", mapRequest.get("email"), ex.getMessage());
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Incorrect email or password here ");
		} catch (DisabledException ex) {
			log.error("Account disabled for user {}: {}", mapRequest.get("email"), ex.getMessage());
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Account is disabled");
		} catch (LockedException ex) {
			log.error("Account locked for user {}: {}", mapRequest.get("email"), ex.getMessage());
			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Account is locked");
		} catch (Exception ex) {
			log.error("Unexpected error during login: {}", ex.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Something went wrong. Please try again later");
		}
	}

	@Override
	public ResponseEntity<List<UserWrapper>> getAllUser() {
		try {
			if (jwtFilter.isAdmin()) {
				List<UserWrapper> list = userDao.getAllUser("user");
				return new ResponseEntity<>(list, HttpStatus.OK);
			} else {
				return new ResponseEntity<>(new ArrayList<>(), HttpStatus.UNAUTHORIZED);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return new ResponseEntity<>(new ArrayList<>(), HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@Override
	public ResponseEntity<String> update(Map<String, String> mapRequest) {
		try {
			if (jwtFilter.isAdmin()) {
				Optional<User> optional = userDao.findById(Integer.parseInt(mapRequest.get("id")));
				if (!optional.isEmpty()) {
					userDao.updateStatus(mapRequest.get("status"), Integer.parseInt(mapRequest.get("id")));
					sendMailToAllAdmin(mapRequest.get("status"), optional.get().getEmail(),
							userDao.getAllAdmin("admin"));
					return AuthUtils.getResponseEntity("User status updated successfully", HttpStatus.OK);
				} else {
					return AuthUtils.getResponseEntity("User id does not exist", HttpStatus.OK);
				}
			} else {
				return AuthUtils.getResponseEntity(AuthConstents.UNAUTHORIZED_ACCESS, HttpStatus.UNAUTHORIZED);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return AuthUtils.getResponseEntity(AuthConstents.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	private void sendMailToAllAdmin(String status, String user, List<String> allAdmin) {
		allAdmin.remove(jwtFilter.getCurrentUser());
		if (status != null && status.equalsIgnoreCase("true")) {
			emailUtils.sendSimpleMessage(jwtFilter.getCurrentUser(), "Account approved",
					"User :-" + user + "\n is approved by \n ADMIN: -" + jwtFilter.getCurrentUser(), allAdmin);
		} else {
			emailUtils.sendSimpleMessage(jwtFilter.getCurrentUser(), "Account disabled",
					"User :-" + user + "\n is disabled by \n ADMIN: -" + jwtFilter.getCurrentUser(), allAdmin);
		}
	}

	@Override
	public ResponseEntity<String> checkToken() {	
		return AuthUtils.getResponseEntity("true", HttpStatus.OK);
	}

	@Override
	public ResponseEntity<String> changePassword(Map<String,String> mapRequest) {
	    try {
	        // Add validation here
	        if (mapRequest == null || !mapRequest.containsKey("oldPassword") || !mapRequest.containsKey("newPassword")) {
	            System.out.println("Missing required fields. Map contents: " + mapRequest);
	            return AuthUtils.getResponseEntity("oldPassword and newPassword are required", HttpStatus.BAD_REQUEST);
	        }
	        
	        String oldPassword = mapRequest.get("oldPassword");
	        String newPassword = mapRequest.get("newPassword");
	        
	        // Check if passwords are null or empty
	        if (oldPassword == null || oldPassword.trim().isEmpty() || 
	            newPassword == null || newPassword.trim().isEmpty()) {
	            return AuthUtils.getResponseEntity("Passwords cannot be null or empty", HttpStatus.BAD_REQUEST);
	        }
	        
	        User userObj = userDao.findByEmail(jwtFilter.getCurrentUser());
	        if (userObj != null) {
	            if (passwordEncoder.matches(oldPassword, userObj.getPassword())) {
	                userObj.setPassword(passwordEncoder.encode(newPassword));
	                userDao.save(userObj);
	                return AuthUtils.getResponseEntity("Password updated successfully", HttpStatus.OK);
	            }
	            return AuthUtils.getResponseEntity("Incorrect old password please try again later", HttpStatus.BAD_REQUEST);
	        }
	        return AuthUtils.getResponseEntity(AuthConstents.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
	    } catch (Exception ex) {
	        ex.printStackTrace();
	    }
	    return AuthUtils.getResponseEntity(AuthConstents.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@Override
	public ResponseEntity<String> forgotpassword(Map<String, String> requestMap) {
		try {
			User user= userDao.findByEmail(requestMap.get("email"));
			if(!Objects.isNull(user) && !Strings.isNullOrEmpty(user.getEmail())) {
				emailUtils.forgotMail(user.getEmail(), "Credentials by Cafe Management System", user.getPassword());
			return AuthUtils.getResponseEntity("Check your mail for credentials", HttpStatus.OK);
			}
		}catch(Exception ex) {
			
		}
		return AuthUtils.getResponseEntity(AuthConstents.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
		
	}
	
	
		
}