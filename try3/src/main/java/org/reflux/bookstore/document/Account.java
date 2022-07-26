package org.reflux.bookstore.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.reflux.util.formatter.DateFormat;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.validation.Valid;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
@Document("accounts")
@EqualsAndHashCode
public class Account implements Serializable {
    public static class Authority {
        public static final String ROLE_USER = "ROLE_USER";
        public static final String ROLE_ADMIN = "ROLE_ADMIN";
    }

    @Id
    private String id;
    private String firstName;
    private String lastName;
    @DateFormat(format = "YYYY-MM-DD")
    private Date dateOfBirth;
    @Valid
    @Builder.Default
    private Address address = new Address();
    @NotBlank
    @Email
    private String emailAddress;
    @NotBlank
    @Indexed(unique = true)
    private String username;
    @NotBlank
    private String password;
    @Builder.Default
    private List<Order> orders = new ArrayList<>();
    @Builder.Default
    private List<String> roles = new ArrayList<>();

    public Account addOrder(Order order) {
        orders.add(order);
        order.setAccount(this);
        return this;
    }
}
