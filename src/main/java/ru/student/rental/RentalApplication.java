package ru.student.rental;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.student.rental.model.Owner;
import ru.student.rental.model.Property;
import ru.student.rental.model.RentalContract;
import ru.student.rental.model.Tenant;
import ru.student.rental.repository.InMemoryRentalContractRepository;
import ru.student.rental.repository.RentalContractRepository;
import ru.student.rental.service.RentalService;

import java.time.LocalDate;

/**
 * Точка сборки приложения и демонстрация основного сценария.
 */
public final class RentalApplication {

    private static final Logger LOGGER = LoggerFactory.getLogger(RentalApplication.class);

    private RentalApplication() {
    }

    public static void main(String[] args) {
        RentalContractRepository repository = new InMemoryRentalContractRepository();
        RentalService rentalService = new RentalService(repository);

        Owner owner = new Owner(1, "Анна Петрова");
        Property apartment = new Property(1, "Москва, ул. Тверская, д. 10", owner);
        Tenant tenant = new Tenant(1, "Иван Соколов");
        RentalContract contract = new RentalContract(
                1,
                apartment,
                tenant,
                LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 11, 1)
        );

        rentalService.createContract(contract);
        LOGGER.info(
                "Договор {} оформлен: {}, арендатор {}, период {} — {}",
                contract.id(),
                contract.property().address(),
                contract.tenant().fullName(),
                contract.startDate(),
                contract.endDate()
        );

        RentalContract overlapping = new RentalContract(
                2,
                apartment,
                new Tenant(2, "Мария Волкова"),
                LocalDate.of(2026, 10, 20),
                LocalDate.of(2026, 11, 20)
        );
        try {
            rentalService.createContract(overlapping);
        } catch (IllegalStateException exception) {
            LOGGER.info("Повторное бронирование отклонено: {}", exception.getMessage());
        }

        try {
            rentalService.createContract(contract);
        } catch (IllegalArgumentException exception) {
            LOGGER.info("Повторный номер договора отклонен: {}", exception.getMessage());
        }
    }
}
