package com.example.repository;

import com.example.exception.NotFoundException;
import com.example.model.Post;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class PostRepository {

    private static final AtomicLong COUNTER = new AtomicLong(1);
    private static final Map<Long, Post> posts = new ConcurrentHashMap<>();

    public List<Post> all() {
        return new ArrayList<>(posts.values());
    }

    public Optional<Post> getById(long id) {
        return Optional.ofNullable(posts.get(id));
    }

    public Post save(Post post) {
        if (post.getId() == 0) {
            long id = COUNTER.incrementAndGet();
            post.setId(id);
            posts.put(id, post);
        } else {
            if (posts.containsKey(post.getId())) {
                posts.put(post.getId(), post);
            } else {
                throw new NotFoundException("Post not found");
            }
        }
        return post;
    }

    public void removeById(long id) {
        if (posts.remove(id) == null) {
            throw new NotFoundException("Can't delete: post not found");
        }
    }
}
