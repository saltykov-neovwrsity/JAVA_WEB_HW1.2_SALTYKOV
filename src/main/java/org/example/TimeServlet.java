package org.example;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templateresolver.ServletContextTemplateResolver;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.time.*;
import java.time.format.DateTimeFormatter;

@WebServlet("/time")
public class TimeServlet extends HttpServlet {

    private TemplateEngine templateEngine;

    @Override
    public void init() {
        ServletContextTemplateResolver resolver =
                new ServletContextTemplateResolver(getServletContext());

        resolver.setPrefix("/WEB-INF/templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");

        templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(resolver);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String timezone = req.getParameter("timezone");

        if (timezone == null) {
            Cookie[] cookies = req.getCookies();

            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if ("lastTimezone".equals(cookie.getName())) {
                        timezone = cookie.getValue();
                    }
                }
            }
        }

        ZoneOffset offset = TimezoneUtil.parse(timezone);
        timezone = TimezoneUtil.normalize(timezone);

        if (req.getParameter("timezone") != null) {
            Cookie cookie = new Cookie("lastTimezone", timezone);
            cookie.setMaxAge(60 * 60 * 24 * 5);
            resp.addCookie(cookie);
        }

        ZonedDateTime now = ZonedDateTime.now(offset);

        String time = now.format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        );

        WebContext context = new WebContext(req, resp, getServletContext());
        context.setVariable("time", time);
        context.setVariable("timezone", timezone);

        resp.setContentType("text/html;charset=UTF-8");
        templateEngine.process("time", context, resp.getWriter());
    }
}