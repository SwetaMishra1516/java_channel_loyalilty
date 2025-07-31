package com.wincentive.user_panel.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "state_zone_data")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StateZoneData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long autoId;

    @Column(length = 100)
    private String stateName;

    @Column(length = 20)
    private String zone;
}