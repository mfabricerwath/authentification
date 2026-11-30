package com.inss.authentification.utils;

import java.io.File;
import java.util.Date;

import java.util.HashMap;
import java.util.Map;

import javax.json.JsonException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.google.common.base.Strings;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AuthUtils {

    private AuthUtils() {
    }

    public static ResponseEntity<String> getResponseEntity(String responseMessage, HttpStatus httpStatus) {
        return new ResponseEntity<>(responseMessage, httpStatus);
        
    }
    
    public static String getUUID() {
    	
    	Date date= new Date();
    	Long time=date.getTime();
    	
		return "BILL-"+time;
    	
    }
    
    public static JsonArray getJsonArrayFromString(String data) throws JsonException{
    	JsonArray jsonArray = JsonParser.parseString(data).getAsJsonArray();
		 
    	return jsonArray;
    	
    }
    
    public static Map<String,Object> getMapFromJson(String data){
    	if(!Strings.isNullOrEmpty(data)) {
    		return new Gson().fromJson(data, new TypeToken<Map<String,Object>>(){
    			
    		} .getType());
    	}
		return new HashMap<>();
    }
    
    public static Boolean isFileExist(String path) {
    	log.info("inside isFileExist, path {}"+path);
    	
    	try {
    		File file=new File(path);
    		return (file!=null && file.exists()) ? Boolean.TRUE : Boolean.FALSE;
    	}catch(Exception ex) {
    		ex.printStackTrace();
    		
    	}
    	
    	return false;
    }
    

}