package com.swampgame.common.utils;

import com.swampgame.common.dto.response.ResponseById;

public class ResponseBuilder {
    
    public static ResponseById successfulDeletionById(String entity, Number id) {
        return new ResponseById(
            id, String.format("Succesfully deleted %s with id %d.", entity, id));
    }

    public static ResponseById successfulCreationById(String entity, Number id) {
        return new ResponseById(
        id, String.format("Succesfully created %s with id %d.", entity, id));
    }

     public static ResponseById successfulUpdateById(String entity, Number id) {
        return new ResponseById(
            id, String.format("Succesfully updated %s with id %d.", entity, id));
    }
}

