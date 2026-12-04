package me.earthme.isotope.config.flags;

import me.earthme.isotope.enums.EnumConfigCategory;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface ConfigClassInfo {
    EnumConfigCategory category();

    String name();

    String[] directory() default {};

    String comments() default "";
}
