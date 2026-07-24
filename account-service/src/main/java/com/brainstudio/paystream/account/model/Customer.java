package com.brainstudio.paystream.account.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="customer")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name="emailid", nullable = false, unique = true)
    private String emailId;

    @Enumerated(EnumType.STRING)
    @Column(name="kyc_status", nullable = false)
    private KycStatus kycStatus;
}
