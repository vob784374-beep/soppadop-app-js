package com.contentapp.annotation;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Permission {
    String action() default "";
    String resource() default "";
    String resourceIdParam() default "";
    boolean checkOwnership() default false;
}