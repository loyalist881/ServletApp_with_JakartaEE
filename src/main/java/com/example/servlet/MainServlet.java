package com.example.servlet;

import com.example.config.AppConfig;
import com.example.controller.PostController;
import com.example.repository.PostRepository;
import com.example.service.PostService;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class MainServlet extends HttpServlet {
    private final Map<String, Map<String, Handler>> handlers = new ConcurrentHashMap<>();
    private static final String GET = "GET";
    private static final String POST = "POST";
    private static final String DELETE = "DELETE";
    private static final String PATH = "/api/posts";

    public void addHandler(String method, String path, Handler handler) {
        handlers.putIfAbsent(method, new ConcurrentHashMap<>());
        handlers.get(method).put(path, handler);
    }

    @Override
    public void init() {
        final var context = new AnnotationConfigApplicationContext(AppConfig.class);
        final var controller = context.getBean(PostController.class);
        addHandler(GET, PATH, new Handler() {
            @Override
            public void handle(HttpServletRequest req, HttpServletResponse resp) throws IOException {
                controller.all(resp);
            }
        });

        addHandler(GET, PATH + "/\\d+", new Handler() {
            @Override
            public void handle(HttpServletRequest req, HttpServletResponse resp) throws IOException {
                final var id = parseId(req);
                controller.getById(id, resp);
            }
        });

        addHandler(POST, PATH, new Handler() {
            @Override
            public void handle(HttpServletRequest req, HttpServletResponse resp) throws IOException {
                controller.save(req.getReader(), resp);
            }
        });

        addHandler(DELETE, PATH + "/\\d+", new Handler() {
            @Override
            public void handle(HttpServletRequest req, HttpServletResponse resp) throws IOException {
                final var id = parseId(req);
                controller.removeById(id, resp);
            }
        });
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        final var path = req.getRequestURI();
        final var method = req.getMethod();

        var methodHandlers = handlers.get(method);
        if (methodHandlers != null) {
            for (var entry : methodHandlers.entrySet()) {
                if (path.matches(entry.getKey())) {
                    try {
                        entry.getValue().handle(req, resp);
                        return;
                    } catch (NumberFormatException e) {
                        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        return;
                    } catch (Exception e) {
                        e.printStackTrace();
                        resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                        return;
                    }
                }
            }
        }
        resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
    }

    private long parseId (HttpServletRequest req) throws NumberFormatException {
        final var path = req.getRequestURI();
        return Long.parseLong(path.substring(path.lastIndexOf("/") + 1));
    }
}

