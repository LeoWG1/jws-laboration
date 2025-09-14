package org.example.jwslaboration.repositories;

import org.example.jwslaboration.entities.BlogPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BlogPostRepository extends JpaRepository<BlogPost, Long> {
    List<BlogPost> findAll();
    Optional<BlogPost> findById(long id);
    long count();
}
