package apap.ti._5.accomodation_2306222771_be.restservice;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import apap.ti._5.accomodation_2306222771_be.model.*;
import apap.ti._5.accomodation_2306222771_be.repository.*;
import org.springframework.stereotype.Service;

@Service
public class PropertyRestServiceImpl implements PropertyRestService {

    private final PropertyRepository propertyRepository;

    public PropertyRestServiceImpl(PropertyRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
    }

    @Override
    public List<Property> getAllProperty() {
        return propertyRepository.findAll();
    }

    @Override
    public int totalProperty() {

        List <Property> listProperty = propertyRepository.findAll();
        if (listProperty == null) {
            return 0;
        }
        
        return listProperty.size();
    }
}
