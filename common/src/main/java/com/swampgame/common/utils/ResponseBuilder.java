package com.swampgame.common.utils;

import com.swampgame.common.dto.response.Response;

public class ResponseBuilder {
    
    public static Response successfulDeletionById(String entity, Number id) {
        return new Response(
            id, String.format("Succesfully deleted %s with id %d.", entity, id));
    }

    public static Response successfulCreationById(String entity, Number id) {
        return new Response(
        id, String.format("Succesfully created %s with id %d.", entity, id));
    }

     public static Response successfulUpdateById(String entity, Number id) {
        return new Response(
            id, String.format("Succesfully updated %s with id %d.", entity, id));
    }
}

