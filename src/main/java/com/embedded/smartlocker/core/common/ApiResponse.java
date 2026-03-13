package com.embedded.smartlocker.core.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ApiResponse<T> {
  int code;
  String message;
  T data;

  public static <T> ApiResponse<T> success(T data) {
    return ApiResponse.<T>builder().code(1000).message("success").data(data).build();
  }
}
