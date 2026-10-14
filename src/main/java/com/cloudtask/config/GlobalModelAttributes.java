package com.cloudtask.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAttributes {

    @Value("${app.instance.id:App-Local}")
    private String instanceId;

    @ModelAttribute("instanceId")
    public String populateInstanceId(HttpServletResponse response) {
        // Expose instance ID in the HTTP header for JMeter, curl, and Nginx debugging
        if (response != null) {
            response.setHeader("X-Handled-By", instanceId);
        }
        return instanceId;
    }
}
