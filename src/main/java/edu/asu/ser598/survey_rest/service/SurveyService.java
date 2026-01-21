package edu.asu.ser598.survey_rest.service;


import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.asu.ser598.survey_rest.dto.SurveyInstanceResponse;
import edu.asu.ser598.survey_rest.dto.SurveyInstanceWithItemsResponse;
import edu.asu.ser598.survey_rest.dto.SurveyStatsResponse;
import edu.asu.ser598.survey_rest.dto.SurveyWithItemsResponse;
// import edu.asu.ser598.survey_rest.model.SurveyItem;
import edu.asu.ser598.survey_rest.model.Survey;
import edu.asu.ser598.survey_rest.model.SurveyInstance;
import edu.asu.ser598.survey_rest.model.SurveyItem;
import edu.asu.ser598.survey_rest.model.SurveyItemInstance;
import edu.asu.ser598.survey_rest.repository.InMemoryRepository;


@Service
public class SurveyService {
    
    private static final Logger log = LoggerFactory.getLogger(SurveyService.class);

    @Autowired 
    private InMemoryRepository repository; 

    // initial data

    @PostConstruct
       public void initializeData() {
        // Create 5 survey items
        SurveyItem item1 = createSurveyItem(
            "What is the capital of France?",
            Arrays.asList("London", "Berlin", "Paris", "Madrid"),
            2
        );
        
        SurveyItem item2 = createSurveyItem(
            "Which planet is known as the Red Planet?",
            Arrays.asList("Venus", "Mars", "Jupiter", "Saturn"),
            1
        );
        
        SurveyItem item3 = createSurveyItem(
            "What is 2 + 2?",
            Arrays.asList("3", "4", "5", "6"),
            1
        );
        
        SurveyItem item4 = createSurveyItem(
            "Who wrote 'Romeo and Juliet'?",
            Arrays.asList("Charles Dickens", "William Shakespeare", "Jane Austen", "Mark Twain"),
            1
        );
        
        SurveyItem item5 = createSurveyItem(
            "What is the largest ocean on Earth?",
            Arrays.asList("Atlantic", "Indian", "Arctic", "Pacific"),
            3
        );
        
        // Create 2 surveys
        Survey survey1 = createSurvey("Geography and Science Quiz");
        addItemToSurvey(survey1.getId(), item1.getId());
        addItemToSurvey(survey1.getId(), item2.getId());
        addItemToSurvey(survey1.getId(), item5.getId());
        completeSurvey(survey1.getId());
        
        Survey survey2 = createSurvey("General Knowledge Quiz");
        addItemToSurvey(survey2.getId(), item3.getId());
        addItemToSurvey(survey2.getId(), item4.getId());
        addItemToSurvey(survey2.getId(), item1.getId());
        completeSurvey(survey2.getId());
        // Create 1 survey instance
        createSurveyInstance(survey1.getId(), "TestUser");

        
        log.info("Bootstrap data initialized:");
        log.info("- 5 survey items created");
        log.info("- 2 surveys created and completed");
        log.info("- 1 survey instance created for TestUser");
    
    
    }

// API 1 : create survey item 
    public SurveyItem createSurveyItem(String questionStem, List<String> possibleAnswers, int correctAnswer) {
        if(questionStem == null || questionStem.trim().isEmpty() ){ 
            throw new IllegalArgumentException("Question stem cannot be null or empty");
        
        }

        if(possibleAnswers == null || possibleAnswers.isEmpty()){ 
            throw new IllegalArgumentException("Possible answers cannot be null or empty");
        }

        if(correctAnswer < 0 || correctAnswer >= possibleAnswers.size()){ 
            throw new IllegalArgumentException("COrrect answer  index out of bounds");
        }

        SurveyItem item = new SurveyItem(questionStem, possibleAnswers, correctAnswer);
        repository.saveSurveyItem(item);
        return item;
    }

    // API 2 create survey 
    public Survey createSurvey(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Survey name cannot be empty");
        }
        
        Survey survey = new Survey(name);
        repository.saveSurvey(survey);
        return survey;
    }

    public List<SurveyItem> getAllSurveyItems() {
        return repository.getAllSurveyItems();
    }

    public SurveyItem getSurveyItem(String itemId) {
        return repository.getSurveyItem(itemId)
            .orElseThrow(() -> new RuntimeException("Survey item not found: " + itemId));
    }

    // API 3 add item to survey 
    public Survey addItemToSurvey(String surveyId, String itemId){ 
      Survey survey = repository.getSurvey(surveyId)
        .orElseThrow(() -> new RuntimeException("Survey not found: " + surveyId));

    SurveyItem item = repository.getSurveyItem(itemId)
            .orElseThrow(() -> new RuntimeException("Survey item not found: " + itemId));


        if(survey.getState() == Survey.State.DELETED){ 
            throw new IllegalStateException("Cannot add item to deleted survey");
        }
         if (survey.getState() == Survey.State.COMPLETED) {
            throw new IllegalStateException("Cannot modify completed survey");
        }

        survey.addSurveyItem(itemId); 
        repository.saveSurvey(survey);
        return survey;



    }

    // API 4 get all surveys 
    public List<Survey> getAllSurveys(){ 
        return repository.getAllSurveys();
    }

    public List<SurveyItem> getSurveyItemsForSurvey(String surveyId) {
        Survey survey = repository.getSurvey(surveyId)
            .orElseThrow(() -> new RuntimeException("Survey not found: " + surveyId));

        return survey.getSurveyItemIds().stream()
            .map(itemId -> repository.getSurveyItem(itemId)
                .orElseThrow(() -> new RuntimeException("Survey item not found: " + itemId)))
            .collect(Collectors.toList());
    }

    public List<SurveyInstance> getSurveyInstancesBySurvey(String surveyId) {
        repository.getSurvey(surveyId)
            .orElseThrow(() -> new RuntimeException("Survey not found: " + surveyId));
        return repository.getSurveyInstancesBySurvey(surveyId);
    }


    // API 5 creae survey instance 
      public SurveyInstanceResponse createSurveyInstance(String surveyId, String userName) {
        if (userName == null || userName.trim().isEmpty()) {
            throw new IllegalArgumentException("User name cannot empty");
        }
        
        Survey survey = repository.getSurvey(surveyId)
        .orElseThrow(() -> new RuntimeException("Survey not found: " + surveyId));
        
        if (!survey.canStartInstance()) {
            throw new IllegalStateException("Survey must COMPLETED state to start instances");
        }
        
        // Create survey item instances
        List<SurveyItemInstance> itemInstances = new ArrayList<>();
        List<String> itemInstanceIds = new ArrayList<>();
        
        for (String itemId : survey.getSurveyItemIds()) {
    SurveyItem item = repository.getSurveyItem(itemId)
        .orElseThrow(() -> new RuntimeException("Survey item not found: " + itemId));

    String tempInstanceId = UUID.randomUUID().toString();
    SurveyItemInstance itemInstance = new SurveyItemInstance(item, tempInstanceId);
    itemInstances.add(itemInstance);
    itemInstanceIds.add(itemInstance.getId());
}

        
        // create survey instance
        SurveyInstance instance = new SurveyInstance(surveyId, userName, itemInstanceIds);
        
        // update item instances with right survey instance ID
        for (SurveyItemInstance itemInstance : itemInstances) {
            SurveyItemInstance correctedInstance = new SurveyItemInstance(
                itemInstance.getId(),
                itemInstance.getSurveyItemId(),
                instance.getId(), // right survey instance ID
                itemInstance.getQuestionStem(),
                itemInstance.getPossibleAnswers(),
                itemInstance.getCorrectAnswer(),
                null, null, SurveyItemInstance.State.NOT_COMPLETED
            );
            repository.saveSurveyItemInstance(correctedInstance);
        }
        
        repository.saveSurveyInstance(instance);
        
        return new SurveyInstanceResponse(instance);
    }

    // API 7 answer survey item 
    public SurveyItemInstance answerSurveyItem(String instanceId, String itemInstanceId, int answerChoice) {
      SurveyInstance instance = repository.getSurveyInstance(instanceId)
        .orElseThrow(() -> new RuntimeException("Survey instance not found: " + instanceId));
        
        if (instance.isCompleted()) {
            throw new IllegalStateException("Cannot modify completed survey instance");
        }
        
        SurveyItemInstance itemInstance = repository.getSurveyItemInstance(itemInstanceId)
        .orElseThrow(() -> new RuntimeException("Survey item instance not found: " + itemInstanceId));
        
        if (!itemInstance.getSurveyInstanceId().equals(instanceId)) {
            throw new IllegalArgumentException("Item instance does not belong to this survey instance");
        }
        
        itemInstance.answer(answerChoice);
        repository.saveSurveyItemInstance(itemInstance);
        
      
        updateSurveyInstanceProgress(instance);
        
        return itemInstance;
    }

    // API 8 get survey instace by uuid
    public List<SurveyInstance> getSurveyInstancesByState(SurveyInstance.State state) {
        return repository.getAllSurveyInstances().stream()
            .filter(instance -> instance.getState() == state)
            .collect(Collectors.toList());
    }
    
    public List<SurveyInstance> getAllSurveyInstances() {
        return repository.getAllSurveyInstances();
    }

    // API 9 get survey instance with items 
    public SurveyInstanceWithItemsResponse getSurveyInstanceWithItems(String instanceId) {
        SurveyInstance instance = repository.getSurveyInstance(instanceId)
            .orElseThrow(() -> new RuntimeException("Survey instance not found: " + instanceId));
        
        List<SurveyItemInstance> items;
        items = instance.getSurveyItemInstanceIds().stream()
                .map(itemId -> repository.getSurveyItemInstance(itemId)
                        .orElseThrow(() -> new RuntimeException("Survey item instance not found: " + itemId)))
                .collect(Collectors.toList());
        
        return new SurveyInstanceWithItemsResponse(instance, items);
    }

    // API 10 delete survey 
    public void deleteSurvey(String surveyId) {
        Survey survey = repository.getSurvey(surveyId)
            .orElseThrow(() -> new RuntimeException("Survey not found: " + surveyId));
        
        survey.delete();
        repository.saveSurvey(survey);
    }

    // update survey instance 
    public Survey completeSurvey(String surveyId) {
        Survey survey = repository.getSurvey(surveyId)
            .orElseThrow(() -> new RuntimeException("Survey not found: " + surveyId));
        
        survey.complete();
        repository.saveSurvey(survey);
        return survey;
    }


    private void updateSurveyInstanceProgress(SurveyInstance instance) {
        List<SurveyItemInstance> items = (List<SurveyItemInstance>) instance.getSurveyItemInstanceIds().stream()
            .map(itemId -> repository.getSurveyItemInstance(itemId).orElse(null))
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
        
        int completedCount = (int) items.stream()
            .filter(item -> item.getState() == SurveyItemInstance.State.COMPLETED)
            .count();
        
        if (completedCount == items.size()) {
            // All items completed
            int correctCount = (int) items.stream()
                .filter(item -> Boolean.TRUE.equals(item.getIsCorrect()))
                .count();
            
            instance.complete(correctCount);
            
            // Mark all item instances as part of completed survey
            items.forEach(item -> {
                item.setSurveyInstanceCompleted();
                repository.saveSurveyItemInstance(item);
            });
        } else if (completedCount > 0) {
            instance.updateProgress(completedCount);
        }
        
        repository.saveSurveyInstance(instance);
    }

    public SurveyWithItemsResponse getSurveyWithItems(String surveyId) {
        Survey survey = repository.getSurvey(surveyId)
        .orElseThrow(() -> new RuntimeException("Survey not found: " + surveyId));
        List<SurveyItem> items = getSurveyItemsForSurvey(surveyId);
        return new SurveyWithItemsResponse(survey, items);
    }

    public SurveyStatsResponse getSurveyStats() {
        Map<String, Integer> baseStats = repository.getStatistics();
        Map<String, Integer> surveyStates = new HashMap<>();
        for (Survey.State state : Survey.State.values()) {
            surveyStates.put(state.name(), 0);
        }
        for (Survey survey : repository.getAllSurveys()) {
            surveyStates.put(survey.getState().name(), surveyStates.get(survey.getState().name()) + 1);
        }

        Map<String, Integer> instanceStates = new HashMap<>();
        for (SurveyInstance.State state : SurveyInstance.State.values()) {
            instanceStates.put(state.name(), 0);
        }
        for (SurveyInstance instance : repository.getAllSurveyInstances()) {
            instanceStates.put(instance.getState().name(), instanceStates.get(instance.getState().name()) + 1);
        }

        return new SurveyStatsResponse(
            baseStats.getOrDefault("surveyItems", 0),
            baseStats.getOrDefault("surveys", 0),
            baseStats.getOrDefault("surveyInstances", 0),
            baseStats.getOrDefault("surveyItemInstances", 0),
            surveyStates,
            instanceStates
        );
    }

    


}
