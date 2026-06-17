package ru.netology.controller;

import com.google.gson.Gson;
import ru.netology.exception.NotFoundException;
import ru.netology.model.Post;
import ru.netology.service.PostService;

import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class PostController {
    private final PostService service;
    private final Gson gson = new Gson();

    public PostController(PostService service) {
        this.service = service;
    }

    public void all(HttpServletResponse resp) throws IOException {
        final List<Post> data = service.all();
        writeJson(resp, data);
    }

    public void getById(long id, HttpServletResponse resp) throws IOException {
        try {
            final Post post = service.getById(id);
            writeJson(resp, post);
        } catch (NotFoundException e) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    public void save(BufferedReader reader, HttpServletResponse resp) throws IOException {
        try {
            final Post post = gson.fromJson(reader, Post.class);
            final Post saved = service.save(post);
            resp.setStatus(HttpServletResponse.SC_OK);
            writeJson(resp, saved);
        } catch (NotFoundException e) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    public void removeById(long id, HttpServletResponse resp) throws IOException {
        try {
            service.removeById(id);
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (NotFoundException e) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void writeJson(HttpServletResponse resp, Object data) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        gson.toJson(data, out);
        out.flush();
    }
}