package edu.asu.ser598.survey_rest.repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

import edu.asu.ser598.survey_rest.model.*;
import edu.asu.ser598.survey_rest.model.SurveyItem;


@Repository
public class InMemoryRepository {

    private final Map<String, SurveyItem> surveyItems = new ConcurrentHashMap<>();
    private final Map<String, Survey> surveys = new ConcurrentHashMap<>();
    private final Map<String, SurveyInstance> surveyInstances= new ConcurrentHashMap<>();
    private final Map<String, SurveyItemInstance> surveyItemInstances = new ConcurrentHashMap<>();


    // survey item ops : SurveyItem
    public void saveSurveyItem(SurveyItem item){ 
        surveyItems.put(item.getId(), item);
    }

    public Optional<SurveyItem> getSurveyItem(String id){ 
        return Optional.ofNullable(surveyItems.get(id));
    }

    public List<SurveyItem> getAllSurveyItems(){ 
        return new ArrayList<>(surveyItems.values());
    }

    // survey instance ops  : saveSurvey

    public void saveSurvey(Survey survey){ 
        surveys.put(survey.getId(), survey);
    }

    public Optional<Survey> getSurvey(String id) {
        return Optional.ofNullable(surveys.get(id));
    }
    
    public List<Survey> getAllSurveys() {
        return new ArrayList<>(surveys.values());
    }

    public void deleteSurvey(String id){ 
        Survey survey = surveys.get(id);
        if(survey != null){ 
            survey.delete();
            surveys.put(id, survey);
        }
    }

// survey instance ops  : saveSurveyInstance
    public void saveSurveyInstance(SurveyInstance instance){ 
        surveyInstances.put(instance.getId(), instance);

    }

    public Optional<SurveyInstance> getSurveyInstance(String id){ 
        return Optional.ofNullable(surveyInstances.get(id));

    }

    public List<SurveyInstance> getAllSurveyInstances(){
        return new ArrayList<>(surveyInstances.values());
    }

    public List<SurveyInstance> getSurveyInstancesBySurvey(String surveyId) {
        return surveyInstances.values().stream()
            .filter(instance -> instance.getSurveyId().equals(surveyId))
            .collect(Collectors.toList());
    }

    // survey item instance ops : saveSurveyItemInstance
    public void saveSurveyItemInstance(SurveyItemInstance itemInstance){ 
        surveyItemInstances.put(itemInstance.getId(), itemInstance);
    }

    public Optional<SurveyItemInstance> getSurveyItemInstancesBySurveyInstance(String instanceId){
        return surveyItemInstances.values().stream()
            .filter(itemInstance -> itemInstance.getSurveyInstanceId().equals(instanceId))
            .findFirst();

    }

    // method to look items instances by id 
    public Optional<SurveyItemInstance> getSurveyItemInstance(String id){ 
        return Optional.ofNullable(surveyItemInstances.get(id));
    }
    

    // utility methods 
    public void clearAll(){ 
        surveyItems.clear();
        surveys.clear();
        surveyInstances.clear();
        surveyItemInstances.clear();
    }


    public Map<String, Integer> getStatistics(){ 
        Map<String, Integer> stats = new HashMap<>(); 
        stats.put("surveyItems", surveyItems.size());
        stats.put("surveys", surveys.size());
        stats.put("surveyInstances", surveyInstances.size());
        stats.put("surveyItemInstances", surveyItemInstances.size());
        return stats;
    }
}
