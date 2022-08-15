package com.webflux.service.customer;

import com.webflux.model.Address;
import com.webflux.model.Customer;
import com.webflux.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class})
class SimpleCustomerServiceTest {
    public static final String TEST_COMPANY = "test-company";
    public static final String EMAIL_COS_COM = "email@cos.com";
    public static final String TAX_ID = "000-000-00-00";
    public static final String CUSTOMER_ID = UUID.randomUUID().toString();
    @Mock
    CustomerRepository repository;
    @InjectMocks
    SimpleCustomerService customerService;

    @Test
    void create_onSuccess_monoWithInstanceIsReturned() {
        //given
        String expectedCustomerId = CUSTOMER_ID;
        Address billingAddress = getDummyAddres();
        Customer entity = getCustomCustomer(null, TEST_COMPANY, EMAIL_COS_COM, TAX_ID, billingAddress,
                billingAddress);
        when(repository.save(any(Customer.class))).thenAnswer(answer -> {
            Customer arg = answer.getArgument(0, Customer.class);
            return Mono.just(getCustomCustomer(expectedCustomerId, arg.getCompanyName(), arg.getCompanyEmail(),
                    arg.getTaxId(), arg.getBillingAddress(), arg.getShippingAddress()));
        });

        //when
        Mono<Customer> publisher = customerService.create(entity);

        //then
        StepVerifier.create(publisher)
                .assertNext(result -> {
                    assertThat(result).satisfies(customer -> {
                        assertThat(customer.getCustomerId()).isEqualTo(expectedCustomerId);
                        assertThat(customer.getCompanyName()).isEqualTo(TEST_COMPANY);
                        assertThat(customer.getCompanyEmail()).isEqualTo(EMAIL_COS_COM);
                        assertThat(customer.getTaxId()).isEqualTo(TAX_ID);
                    });
                })
                .verifyComplete();
    }

    @Test
    void update_onSuccess_monoWithInstanceIsReturned() {
        //given
        String expectedCustomerId = CUSTOMER_ID;
        Address billingAddress = getDummyAddres();
        Customer entity = getCustomCustomer(expectedCustomerId, TEST_COMPANY, EMAIL_COS_COM, TAX_ID, billingAddress,
                billingAddress);
        when(repository.save(any(Customer.class))).thenAnswer(answer -> {
            Customer arg = answer.getArgument(0, Customer.class);
            return Mono.just(getCustomCustomer(expectedCustomerId, arg.getCompanyName(), arg.getCompanyEmail(),
                    arg.getTaxId(), arg.getBillingAddress(), arg.getShippingAddress()));
        });

        //when
        Mono<Customer> publisher = customerService.update(entity);

        //then
        StepVerifier.create(publisher)
                .assertNext(result -> {
                    assertThat(result).satisfies(customer -> {
                        assertThat(customer.getCustomerId()).isEqualTo(expectedCustomerId);
                        assertThat(customer.getCompanyName()).isEqualTo(TEST_COMPANY);
                        assertThat(customer.getCompanyEmail()).isEqualTo(EMAIL_COS_COM);
                        assertThat(customer.getTaxId()).isEqualTo(TAX_ID);
                    });
                })
                .verifyComplete();
    }

    @Test
    void findAll_onEmptyDB_emptyFluxIsReturned() {
        //given
        when(repository.findAll()).thenReturn(Flux.empty());

        //when
        Flux<Customer> publisher = customerService.findAll();

        //then
        StepVerifier.create(publisher)
                .expectNextCount(0L)
                .verifyComplete();
    }

    @Test
    void findAll_onPopulatedDB_fluxIsReturned() {
        //given
        int expectedSize = 10;
        when(repository.findAll()).thenReturn(Flux.fromIterable(getCustomerList(expectedSize)));

        //when
        //then
        StepVerifier.create(customerService.findAll())
                .expectNextCount(expectedSize)
                .verifyComplete();
    }

    @Test
    void findById_onMatch_populatedMonoIsReturned() {
        //given
        String customerId = CUSTOMER_ID;
        Address billingAddress = getDummyAddres();
        Customer expectedCustomer = getCustomCustomer(customerId, TEST_COMPANY, EMAIL_COS_COM, TAX_ID, billingAddress, billingAddress);
        when(repository.findById(anyString())).thenReturn(Mono.just(expectedCustomer));

        //when
        Mono<Customer> publisher = customerService.findById(customerId);

        //then
        StepVerifier.create(publisher)
                .assertNext(result -> {
                    assertThat(result).satisfies(customer -> {
                        assertThat(customer.getCustomerId()).isEqualTo(customerId);
                        assertThat(customer.getCompanyName()).isEqualTo(TEST_COMPANY);
                        assertThat(customer.getCompanyEmail()).isEqualTo(EMAIL_COS_COM);
                        assertThat(customer.getTaxId()).isEqualTo(TAX_ID);
                    });
                })
                .verifyComplete();
    }

    @Test
    void findById_onMissingId_emptyMonoIsReturned() {
        //given
        String customerId = CUSTOMER_ID;
        when(repository.findById(anyString())).thenReturn(Mono.empty());

        //when
        Mono<Customer> publisher = customerService.findById(customerId);

        //then
        StepVerifier.create(publisher)
                .expectNextCount(0L)
                .verifyComplete();
    }

    @Test
    void remove_onAny_monoOfVoidIsReturned() {
        //given
        String customerId = CUSTOMER_ID;
        when(repository.deleteById(anyString())).thenReturn(Mono.empty().then());

        //when
        Mono<Void> publisher = customerService.remove(customerId);

        //then
        verify(repository).deleteById(customerId);
        StepVerifier.create(publisher)
                .expectNextCount(0L)
                .verifyComplete();
    }

    private Customer getCustomCustomer(String customerId, String companyName, String companyEmail, String taxId, Address billingAddress, Address shippingAddress) {
        return new Customer(customerId, companyName, companyEmail,
                taxId, billingAddress, shippingAddress);
    }

    private List<Customer> getCustomerList(int amount) {
        List<Customer> customers = new ArrayList<>();
        Address billingAddress = getDummyAddres();
        for (int i = 0; i < amount; i++) {
            customers.add(getCustomCustomer(UUID.randomUUID().toString(), TEST_COMPANY + i, EMAIL_COS_COM, TAX_ID, billingAddress, billingAddress));
        }
        return customers;
    }

    private Address getDummyAddres() {
        return new Address("addressline", "postalcode", "city");
    }
}