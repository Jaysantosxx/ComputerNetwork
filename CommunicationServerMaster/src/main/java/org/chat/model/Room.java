package org.chat.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "Room")
@Data
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = true)
    private String name;

    @Column(nullable = false)
    private boolean privateRoom;

    @ManyToOne
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;
}