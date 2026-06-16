package com.ds.dao.entity;

import lombok.*;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.experimental.SuperBuilder;


@Entity
@Table(name = "sponsor")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class SponsorEntity {

    @Id
    private Long id;

    private String name;

    private String organization;

    private String type;

    private String url;

    private String memo;

    @Setter
    @Getter
    private String filepath;

    private String successRate;

}
