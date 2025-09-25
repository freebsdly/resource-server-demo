package com.example.resourceserverdemo.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiBody<T>
{
    private int code;
    private String message;
    private T data;

    public static <T> ApiBody<T> success(T data)
    {
        return new ApiBody<>(0, "success", data);
    }

    public static <T> ApiBody<T> failure(int code, String message)
    {
        return new ApiBody<>(code, message, null);
    }
}
