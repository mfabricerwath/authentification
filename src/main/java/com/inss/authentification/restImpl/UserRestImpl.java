package com.inss.authentification.restImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.inss.authentification.constents.AuthConstents;
import com.inss.authentification.rest.UserRest;
import com.inss.authentification.service.UserService;
import com.inss.authentification.utils.AuthUtils;
import com.inss.authentification.wrapper.UserWrapper;



@RestController
public class UserRestImpl implements UserRest {

	private final UserService userService;
	
    public UserRestImpl(UserService userService) {
        this.userService = userService;
    }
	

	@Override
	public ResponseEntity<String> SignUp(Map<String, String> RequestMap) {
		 try {
	            return userService.signUp(RequestMap);
	        } catch (Exception ex) {
	            ex.printStackTrace();
	        }
	        return AuthUtils.getResponseEntity(AuthConstents.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@Override
	public ResponseEntity<String> login(Map<String, String> RequestMap) {
		try {
			return userService.login(RequestMap);
		}catch(Exception ex) {
			ex.printStackTrace();
		}
		 return AuthUtils.getResponseEntity(AuthConstents.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@Override
	public ResponseEntity<List<UserWrapper>> getAllUser() {
		try {
			return userService.getAllUser();
			
		}catch(Exception ex) {
			ex.printStackTrace();
		}
		return new ResponseEntity<List<UserWrapper>>(new ArrayList<>(), HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@Override
	public ResponseEntity<String> update(Map<String, String> RequestMap) {
		try {
			return userService.update(RequestMap);
		}catch(Exception ex) {
			ex.printStackTrace();
		}
		return new ResponseEntity<String>(AuthConstents.SOMETHING_WENT_WRONG,HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@Override
	public ResponseEntity<String> checkToken() {
		try {
			return userService.checkToken();
		}catch(Exception ex){
			ex.printStackTrace();
		}
		return new ResponseEntity<String>(AuthConstents.SOMETHING_WENT_WRONG,HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@Override
	public ResponseEntity<String> changePassword(Map<String, String> mapRequest) {
		try {
			return userService.changePassword(mapRequest);
		}catch(Exception ex) {
			ex.printStackTrace();
		}
		return new ResponseEntity<String>(AuthConstents.SOMETHING_WENT_WRONG,HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@Override
	public ResponseEntity<String> forgotPassword(Map<String, String> RequestMap) {
		try {
			return userService.forgotpassword(RequestMap);
		}catch(Exception ex) {
			ex.printStackTrace();
		}
		return new ResponseEntity<String>(AuthConstents.SOMETHING_WENT_WRONG,HttpStatus.INTERNAL_SERVER_ERROR);
	}

 



}