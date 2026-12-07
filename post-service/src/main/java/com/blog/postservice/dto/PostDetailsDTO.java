package com.blog.postservice.dto;

import java.util.List;


public record PostDetailsDTO(
        PostDTO post,
        UserDTO author,
        List<CommentDTO> comments
) {
}
