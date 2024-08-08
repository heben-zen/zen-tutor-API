package com.heben.zen.tutor.subject;

import jakarta.persistence.*;
import jakarta.persistence.GenerationType;

@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "subject_name_unique", columnNames = "name")
})
public class Subject {
    @Id
    @SequenceGenerator(
            name="subject_sequence",
            sequenceName = "subject_sequence",
            allocationSize = 1
    )
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "subject_sequence"
    )
    private Long id;
    private String name;

    public Subject(long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Subject(String name) {
        this.name = name;
    }

    public Subject(){}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
