package uspace.infra.cabin;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import uspace.domain.cruise.cabin.Cabin;
import uspace.domain.cruise.cabin.CabinId;
import uspace.domain.cruise.cabin.CabinRegistry;
import uspace.domain.cruise.cabin.CabinType;
import uspace.domain.cruise.cabin.Cabins;
import uspace.infra.cabin.dtos.CabinCategoryDto;
import uspace.infra.cabin.dtos.CabinFileDto;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class CabinJsonReader implements CabinRegistry {
    private final Logger logger = LoggerFactory.getLogger(CabinJsonReader.class);
    private final String cabinJsonPath;

    public CabinJsonReader(String cabinJsonPath) {
        this.cabinJsonPath = cabinJsonPath;
    }

    @Override
    public Cabins findAllCabins() {
        CabinFileDto cabinFileDto = readCabinJson();
        List<Cabin> cabins = cabinFileDto.cabins.stream()
                                                .flatMap(categoryDto -> toCabins(categoryDto).stream())
                                                .toList();
        return new Cabins(cabins);
    }

    private List<Cabin> toCabins(CabinCategoryDto categoryDto) {
        CabinType category = CabinType.fromString(categoryDto.category);
        return categoryDto.ids.stream().map(id -> new Cabin(new CabinId(id), category)).toList();
    }

    private CabinFileDto readCabinJson() {
        try {
            return new ObjectMapper().readValue(new File(cabinJsonPath), CabinFileDto.class);
        } catch (IOException e) {
            logger.error("Error while trying to read cabin json file " + cabinJsonPath, e);
            throw new RuntimeException(e);
        }
    }
}
