package com.mark.demo.listener;

import com.mark.demo.annotation.MyShenyuClient;
import com.mark.demo.entity.SimpleRegisterData;
import com.mark.demo.publish.SimpleDisruptorPublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author mk
 * @data 2026/1/4 22:04
 * @description
 */
@Slf4j
@Component
public class SimpleClientRegisterListener implements ApplicationListener<ContextRefreshedEvent> {

    private final SimpleDisruptorPublisher publisher = new SimpleDisruptorPublisher();

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        Map<String, Object> clientBeans = event.getApplicationContext().getBeansWithAnnotation(MyShenyuClient.class);
        if (clientBeans.isEmpty()) {
            return;
        }
        for (Object bean : clientBeans.values()) {
            Class<?> beanClass = bean.getClass();
            MyShenyuClient myShenyuClientAnnotation = AnnotationUtils.findAnnotation(beanClass, MyShenyuClient.class);
            if (myShenyuClientAnnotation == null) {
                continue;
            }
            String serviceName = myShenyuClientAnnotation.serviceName();

            for (Method method : beanClass.getDeclaredMethods()) {
                SimpleRegisterData registerData = new SimpleRegisterData();
                registerData.setServiceName(serviceName);
                if (method.isAnnotationPresent(GetMapping.class)) {
                    GetMapping getMapping = method.getAnnotation(GetMapping.class);
                    registerData.setHttpMethod("GET");
                    registerData.setApiPath(getMapping.value()[0]);
                } else if (method.isAnnotationPresent(PostMapping.class)) {
                    PostMapping postMapping = method.getAnnotation(PostMapping.class);
                    registerData.setHttpMethod("POST");
                    registerData.setApiPath(postMapping.value()[0]);
                } else if (method.isAnnotationPresent(RequestMapping.class)) {
                    RequestMapping requestMapping = method.getAnnotation(RequestMapping.class);
                    String[] paths = requestMapping.value();

                } else {
                    continue;
                }
                publisher.publish(registerData);
            }

        }
    }

    private void publishToPath(String[] paths, SimpleRegisterData registerData, Method method) {
        for (String path : paths) {
            registerData.setApiPath(path);
            List<String> paramNames = new ArrayList<>();
            for (Parameter parameter : method.getParameters()) {
                RequestParam paramAnno = parameter.getAnnotation(RequestParam.class);
                if (paramAnno != null) {
                    paramNames.add(paramAnno.value());
                }
            }
            registerData.setParamNames(paramNames);
        }
    }

}
