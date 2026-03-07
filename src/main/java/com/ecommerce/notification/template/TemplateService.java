package com.ecommerce.notification.template;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class TemplateService {

    private final TemplateEngine templateEngine;

    public String render(String templateId, Map<String, Object> variables) {
        Context context = new Context();
        if (variables != null) {
            variables.forEach(context::setVariable);
        }
        try {
            return templateEngine.process(templateId, context);
        } catch (Exception e) {
            log.warn("Template '{}' not found, using fallback", templateId);
            // Fallback: simple text
            StringBuilder sb = new StringBuilder("<html><body>");
            if (variables != null) {
                variables.forEach((k, v) -> sb.append("<p><b>").append(k).append("</b>: ").append(v).append("</p>"));
            }
            sb.append("</body></html>");
            return sb.toString();
        }
    }
}
