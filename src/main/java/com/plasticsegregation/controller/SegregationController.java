package com.plasticsegregation.controller;

import com.plasticsegregation.database.PlasticItemDAO;
import com.plasticsegregation.model.PlasticItem;
import com.plasticsegregation.model.PlasticType;
import com.plasticsegregation.utils.InputValidator;

import java.util.List;
import java.util.Map;

public class SegregationController {

    private final PlasticItemDAO dao = new PlasticItemDAO();

    /** Validates the input, saves the item, and returns it. Throws IllegalArgumentException on bad input. */
    public PlasticItem segregate(String name, PlasticType type, String weightText) {
        if (type == null) {
            throw new IllegalArgumentException("Please select a plastic type.");
        }
        String cleanName = InputValidator.validateName(name);
        double weight = InputValidator.validateWeight(weightText);
        PlasticItem item = new PlasticItem(cleanName, type, weight);
        dao.save(item);
        return item;
    }

    public List<PlasticItem> getHistory() {
        return dao.findAll();
    }

    public Map<String, Double> getTotalsPerBin() {
        return dao.totalWeightPerBin();
    }
    public void deleteItem(int id) {
        dao.deleteById(id);
    }

    public void clearAll() {
        dao.deleteAll();
    }
}