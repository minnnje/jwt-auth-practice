package com.likelion.jwt.domain.post.service;

import com.likelion.jwt.domain.member.entity.Member;
import com.likelion.jwt.domain.member.repository.MemberRepository;
import com.likelion.jwt.domain.post.dto.request.PostRequest;
import com.likelion.jwt.domain.post.dto.response.PostResponse;
import com.likelion.jwt.domain.post.entity.Post;
import com.likelion.jwt.domain.post.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final MemberRepository memberRepository;

    @Transactional
    public PostResponse create(PostRequest request, String username) {
        Member writer = getMember(username);

        Post post = Post.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .writer(writer)
                .build();

        return new PostResponse(postRepository.save(post));
    }

    @Transactional(readOnly = true)
    public List<PostResponse> getPosts() {
        return postRepository.findAll()
                .stream()
                .map(PostResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public PostResponse getPost(Long postId) {
        return new PostResponse(getPostEntity(postId));
    }

    @Transactional
    public PostResponse update(Long postId, PostRequest request, String username) {
        Post post = getPostEntity(postId);
        checkOwner(post, username);

        post.update(request.getTitle(), request.getContent());
        return new PostResponse(post);
    }

    @Transactional
    public void delete(Long postId, String username) {
        Post post = getPostEntity(postId);
        checkOwner(post, username);

        postRepository.delete(post);
    }

    private Member getMember(String username) {
        return memberRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
    }

    private Post getPostEntity(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("게시글을 찾을 수 없습니다."));
    }

    private void checkOwner(Post post, String username) {
        if (!post.getWriter().getUsername().equals(username)) {
            throw new AccessDeniedException("작성자만 수정하거나 삭제할 수 있습니다.");
        }
    }
}
