package org.example.jwslaboration.controllers;

import org.example.jwslaboration.entities.BlogPost;
import org.example.jwslaboration.services.BlogPostService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/api/v2")
public class BlogPostController {

    private final BlogPostService blogPostService;

    public BlogPostController(BlogPostService blogPostService) {this.blogPostService = blogPostService;}

    @GetMapping("/posts")
    public ResponseEntity<List<BlogPost>> getAllBlogPosts() {
        return ResponseEntity.ok(blogPostService.getAllPosts());
    }

    @GetMapping("/post/{id}")
    public ResponseEntity<Optional<BlogPost>> getBlogPostById(@PathVariable long id) {
        return ResponseEntity.ok(blogPostService.getPostById(id));
    }

    @PostMapping("/newpost")
    public ResponseEntity<BlogPost> createBlogPost(@RequestBody BlogPost blogPost,
                                                   @AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        return new ResponseEntity<>(blogPostService.createBlogPost(blogPost, userId), HttpStatus.CREATED);
    }

    @PutMapping("/updatepost")
    public ResponseEntity<BlogPost> updateBlogPost(@RequestBody BlogPost postDetails) {
        Optional<BlogPost> updatedPost = Optional.ofNullable(blogPostService.updateBlogPost(postDetails));
        return updatedPost.map(ResponseEntity::ok).
                orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/deletepost/{id}")
    public ResponseEntity<String> deleteBlogPost(@PathVariable long id) {
        blogPostService.deleteBlogPost(id);
        return new ResponseEntity<>("Blogg post med ID: " + id +" har raderats.", HttpStatus.OK);

    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Long>> countBlogPosts() {
        long count = blogPostService.countBlogPosts();
        return ResponseEntity.ok(Map.of("count", count));
    }
}
