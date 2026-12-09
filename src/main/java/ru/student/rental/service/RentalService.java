package ru.student.rental.service;

import java.time.LocalDate;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ru.student.rental.model.RentalContract;
import ru.student.rental.repository.RentalContractRepository;

/**
 * Содержит бизнес-логику оформления аренды.
 */
public final class RentalService {

    private static final Logger LOGGER = LoggerFactory.getLogger(RentalService.class);

    private final RentalContractRepository repository;

    /**
     * Constructor Injection: конкретное хранилище передается извне.
     */
    public RentalService(RentalContractRepository repository) {
        this.repository = Objects.requireNonNull(repository, "Хранилище не может быть null");
    }

    public RentalContract createContract(RentalContract contract) {
        Objects.requireNonNull(contract, "Договор не может быть null");
        LOGGER.info(
                "Получен запрос на бронирование объекта {}: договор {}, период {} — {}",
                contract.property().id(),
                contract.id(),
                contract.startDate(),
                contract.endDate()
        );

        if (repository.findById(contract.id()).isPresent()) {
            LOGGER.error(
                    "Не удалось оформить бронирование: договор {} уже существует",
                    contract.id()
            );
            throw new IllegalArgumentException(
                    "Договор с идентификатором " + contract.id() + " уже существует"
            );
        }

        if (!isPropertyAvailable(
                contract.property().id(),
                contract.startDate(),
                contract.endDate()
        )) {
            LOGGER.warn(
                    "Объект {} уже забронирован в выбранный период {} — {}",
                    contract.property().id(),
                    contract.startDate(),
                    contract.endDate()
            );
            throw new IllegalStateException(
                    "Объект уже арендован в выбранный период"
            );
        }

        repository.save(contract);
        LOGGER.info(
                "Бронирование оформлено: договор {}, объект {}, арендатор {}",
                contract.id(),
                contract.property().address(),
                contract.tenant().fullName()
        );
        return contract;
    }

    public boolean isPropertyAvailable(long propertyId, LocalDate startDate, LocalDate endDate) {
        if (propertyId <= 0) {
            throw new IllegalArgumentException("Идентификатор объекта должен быть положительным");
        }
        Objects.requireNonNull(startDate, "Дата начала не может быть null");
        Objects.requireNonNull(endDate, "Дата окончания не может быть null");
        if (!startDate.isBefore(endDate)) {
            throw new IllegalArgumentException("Дата начала должна быть раньше даты окончания");
        }

        return repository.findByPropertyId(propertyId).stream()
                .noneMatch(contract -> contract.overlaps(startDate, endDate));
    }
        // Нарушение правила LineLength: эта строка специально сделана длиннее ста двадцати символов, чтобы Checkstyle завершился ошибкой.
}
