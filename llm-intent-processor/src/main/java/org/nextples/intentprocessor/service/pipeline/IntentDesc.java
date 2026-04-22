package org.nextples.intentprocessor.service.pipeline;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface IntentDesc {
    // Название intent
    String intent();

    // Описание для LLM
    String description();

    // Подсказка по entities (опционально)
    String entitiesHint() default "";

}
