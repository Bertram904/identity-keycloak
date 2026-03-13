package com.embedded.smartlocker.core.common;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public enum ErrorCode {
  UNCATEGORIZED_EXCEPTION(9999, "Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR),
  VALIDATION_ERROR(
      4001, "Validation failed. Please check your input data.", HttpStatus.BAD_REQUEST),
  UNAUTHENTICATED(4010, "You must be logged in to access this resource", HttpStatus.UNAUTHORIZED),
  UNAUTHORIZED(4030, "You do not have permission to perform this action", HttpStatus.FORBIDDEN),

  USER_NOT_FOUND(4041, "User does not exist in the system", HttpStatus.NOT_FOUND),
  LOCKER_ALREADY_IN_USE(4091, "This locker is currently occupied", HttpStatus.CONFLICT),
  OTP_EXPIRED(4002, "Your OTP has expired. Please request a new one.", HttpStatus.BAD_REQUEST),
  OTP_INVALID(4003, "Invalid OTP", HttpStatus.BAD_REQUEST),
  USER_EXISTED(4004, "User already exist", HttpStatus.BAD_REQUEST),

  STATION_NOT_FOUND(5000, "Station not found", HttpStatus.NOT_FOUND),
  STATION_CODE_ALREADY_EXISTS(5001, "Station code already exists in this location", HttpStatus.BAD_REQUEST),
  STATION_MAC_ALREADY_EXISTS(5002, "Station mac already exists in this location", HttpStatus.BAD_REQUEST),

  LOCKER_NOT_FOUND(6000, "Locker not found", HttpStatus.NOT_FOUND),
  LOCKER_LABEL_ALREADY_EXISTS(6001, "Locker label already exists in this station", HttpStatus.BAD_REQUEST),
  LOCKER_BOX_NUMBER_ALREADY_EXISTS(6002, "Box number already exists in this station", HttpStatus.BAD_REQUEST),
  LOCKER_HARDWARE_PIN_ALREADY_EXISTS(6003, "Hardware PIN is already used by another locker in this station", HttpStatus.BAD_REQUEST),
  LOCKER_IN_USE(6004, "Locker in user, you do not deleted it", HttpStatus.BAD_REQUEST)
  ;

  int code;
  String message;
  HttpStatusCode httpStatusCode;
}
