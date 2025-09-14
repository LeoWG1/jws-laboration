package org.example.jwslaboration.services;

import org.example.jwslaboration.entities.BlogPost;
import org.example.jwslaboration.exceptions.ResourceNotFoundException;
import org.example.jwslaboration.repositories.BlogPostRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BlogPostService {

    private final BlogPostRepository blogPostRepository;

    public BlogPostService(BlogPostRepository blogPostRepository) {
        this.blogPostRepository = blogPostRepository;
    }

    public List<BlogPost> getAllPosts() {
        return blogPostRepository.findAll();
    }

    public Optional<BlogPost> getPostById(Long blogId) {
        return blogPostRepository.findById(blogId);
    }

    public BlogPost createBlogPost(BlogPost blogPost, String userId) {

        String currentUser = ((Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal())
                .getClaimAsString("preferred_username");

        blogPost.setAuthor(currentUser);
        blogPost.setPublishedDate(LocalDateTime.now());
        System.out.println("Blogg post skapad av användare med Keycloak ID: " + userId);
        return blogPostRepository.save(blogPost);
    }

    public BlogPost updateBlogPost(BlogPost postDetails) {
        BlogPost blogPost = blogPostRepository.findById(postDetails.getId())
                .orElseThrow(() -> new ResourceNotFoundException("BlogPost", "id not found", postDetails.getId()));

        String currentUser = ((Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal())
                .getClaimAsString("preferred_username");

        if(!blogPost.getAuthor().equals(currentUser)) {
            try {
                throw new AccessDeniedException("Du har ej behörighet till att ändra detta inlägg.");
            } catch (AccessDeniedException e) {
                throw new RuntimeException(e);
            }
        }

        blogPost.setTitle(postDetails.getTitle());
        blogPost.setContent(postDetails.getContent());
        blogPost.setUpdatedDate(LocalDateTime.now());
        return blogPostRepository.save(blogPost);

    }

    public void deleteBlogPost(Long blogId) {
        Optional<BlogPost> blogPostToBeDeleted = blogPostRepository.findById(blogId);
        if(blogPostToBeDeleted.isEmpty()) {
            throw new ResourceNotFoundException("BlogPost", "id not found", blogId);
        }
        BlogPost blogPost = blogPostToBeDeleted.get();

        String currentUser = ((Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal())
                .getClaimAsString("preferred_username");

        boolean isAdmin = SecurityContextHolder.getContext().
                getAuthentication().getAuthorities().stream()
                        .anyMatch(auth -> auth.getAuthority().equals("ROLE_admin"));
        if(!blogPost.getAuthor().equals(currentUser) && !isAdmin) {
            try {
                throw new AccessDeniedException("Du har inte behörighet till att radera detta inlägg.");
            } catch (AccessDeniedException e) {
                throw new RuntimeException(e);
            }
        }

        blogPostRepository.deleteById(blogId);
    }

    public long countBlogPosts() {
        return blogPostRepository.count();
    }
}
