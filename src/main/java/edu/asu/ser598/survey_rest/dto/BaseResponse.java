package edu.asu.ser598.survey_rest.dto;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

abstract class BaseResponse {

    @JsonProperty("_links")
    private Map<String,String> links = new HashMap<>();
    
    public void addLink(String rel, String href) {
        links.put(rel, href);
    }
    public Map<String,String> getLinks() {
        return links;
    }
    public void setLinks(Map<String,String> links) {
        this.links = links;
    }


    
}
