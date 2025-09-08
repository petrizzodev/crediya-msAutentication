package co.com.crediya.r2dbc.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Table("users")
public class UserEntity {

    @Id
    @Column("id_user")
    private Integer userId;

        @Column("first_name")
        private String firstName;

        @Column("last_name")
        private String lastName;

        @Column("email")
        private String email;

        @Column("base_salary")
        private BigDecimal baseSalary;

        @Column("phone_number")
        private String phoneNumber;

        @Column("address")
        private String address;

        @Column("birthday_date")
        private LocalDate birthdayDate;

}
