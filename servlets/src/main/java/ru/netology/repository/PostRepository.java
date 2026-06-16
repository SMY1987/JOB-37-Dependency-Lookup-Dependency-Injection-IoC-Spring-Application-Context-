package ru.netology.repository;

import org.springframework.stereotype.Repository;
import ru.netology.exception.NotFoundException;
import ru.netology.model.Post;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
public class PostRepository {
    private final Map<Long, Post> posts = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(0);

    public List<Post> all() {
        return posts.values().stream()
                .sorted((p1, p2) -> Long.compare(p1.getId(), p2.getId()))
                .collect(Collectors.toList());
    }

    public Optional<Post> getById(long id) {
        return Optional.ofNullable(posts.get(id));
    }

    public Post save(Post post) {
        if (post.getId() == 0) {
            long newId = idCounter.incrementAndGet();
            Post newPost = new Post(newId, post.getContent());
            posts.put(newId, newPost);
            return newPost;
        } else {
            if (!posts.containsKey(post.getId())) {
                throw new NotFoundException("Post with id " + post.getId() + " not found");
            }
            posts.put(post.getId(), post);
            return post;
        }
    }

    public void removeById(long id) {
        if (!posts.containsKey(id)) {
            throw new NotFoundException("Post with id " + id + " not found");
        }
        posts.remove(id);
    }
}