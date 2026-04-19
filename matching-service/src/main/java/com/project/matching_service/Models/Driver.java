package com.project.matching_service.Models;



import lombok.*;
import org.springframework.stereotype.Repository;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

@Data
public class Driver {
    private Long id;
    private String name;
    private boolean available;
}