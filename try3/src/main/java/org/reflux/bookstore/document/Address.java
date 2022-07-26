package org.reflux.bookstore.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
public class Address implements Serializable {
    @NotBlank
    private String street;
    private String houseNumber;
    private String boxNumber;
    @NotBlank
    private String city;
    private String postalCode;
    @NotBlank
    private String country;

    public boolean isEmpty() {
        return street == null && houseNumber == null && boxNumber == null && city == null && postalCode == null && country == null;
    }
}
