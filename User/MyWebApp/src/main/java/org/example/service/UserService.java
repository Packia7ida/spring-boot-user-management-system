package org.example.service;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.example.entity.User;
import org.example.model.BuildMultipleSpecification;
import org.example.model.ColumnDefinition;
import org.example.model.UserData;
import org.example.repository.UserRepository;
import org.example.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import com.google.common.collect.Lists;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private Utils utils;

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public List<User> getAllUsers(){
        return userRepository.findAll();
    }

    public ResponseEntity<?> getByUsername(String username) {
        List<String> userDetails = userRepository.findByUsername(username);
        return ResponseEntity.ok(userDetails);
    }

    public ResponseEntity<?> saveUserData(UserData data){
        if(data == null || data.getUsername()== null ||data.getPassword() ==null){
            return ResponseEntity.badRequest().body("Username and Password are required.");
        }
        User newUser = new User();
        newUser.setUsername(data.getUsername());
        newUser.setPassword(data.getPassword());
        User savedUser = userRepository.save(newUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
    }

    public ResponseEntity<?> updateUser(Long id, UserData data) {
        if (id == null || data == null) {
            return ResponseEntity.badRequest().body("Invalid ID or Data.");
        }
        User existingUser = userRepository.findById(id).orElse(null);
        if (existingUser == null) {
            return new ResponseEntity<>("No Data Found.", HttpStatus.NOT_FOUND);
        }
        existingUser.setUsername(data.getUsername());
        existingUser.setPassword(data.getPassword());
        User updatedUser = userRepository.save(existingUser);
        return ResponseEntity.ok(updatedUser);
    }
    public ResponseEntity<?> deleteUserById(Long id){
        User existingUser = userRepository.findById(id).orElse(null);
        if(existingUser == null){
            return new ResponseEntity<>("No Data Found.",HttpStatus.OK);
        }
        userRepository.deleteById(id);
        return new ResponseEntity<>("Deleted Suceesfully.",HttpStatus.OK);
    }

    public Page<User> getUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public Map<String, UserData> getUserAsMap() {
        return userRepository.findAll()
                .stream()
                .collect(Collectors.toMap(
                        user -> String.valueOf(user.getId()),  // Convert Long ID to String
                        user -> new UserData(user.getUsername(), user.getPassword())
                ));
    }

    @Transactional
    public void importUser(File filePath, SseEmitter emitter) throws IOException {
        CsvMapper csvMapper = new CsvMapper();
        csvMapper.configure(JsonGenerator.Feature.IGNORE_UNKNOWN, true);
        csvMapper.configure(JsonParser.Feature.ALLOW_UNQUOTED_FIELD_NAMES, true);
        CsvSchema csvSchema = CsvSchema.builder().setUseHeader(true).setNullValue("").build();
        List<Object> dataList = csvMapper.readerFor(Map.class).with(csvSchema).readValues(filePath).readAll();
        if (!dataList.isEmpty()) {
            synchronized (this) {
                userRepository.deleteAll();
            }
        }
        ExecutorService sseMvcExecutor = Executors.newSingleThreadExecutor();
        sseMvcExecutor.execute(() -> {
            try {
                setUserCsv(dataList, emitter);
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }
        });
    }

    private void setUserCsv(List<Object> dataList, SseEmitter emitter) throws IOException {
        int numThreads = 10;
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        List<List<Object>> partitions = Lists.partition(dataList, 1000);
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        int totalRecords = dataList.size();
        AtomicInteger i = new AtomicInteger();
        for (List<Object> batch : partitions) {
            futures.add(CompletableFuture.runAsync(() -> {
                List<User> users = new ArrayList<>();
                for (Object data : batch) {
                    Map<String, Object> mapTest = (Map<String, Object>) data;
                    User user = new User();
                    user.setUsername(mapTest.get("Username") == null ? null : mapTest.get("Username").toString());
                    user.setPassword(mapTest.get("Password") == null ? null : mapTest.get("Password").toString());
                    users.add(user);
                    i.incrementAndGet();
                }
               userRepository.saveAll(users);
                try {
                    BigDecimal progressBigInt = new BigDecimal(i.get()).divide(new BigDecimal(totalRecords), 2, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
                    emitter.send("totalRecords :" + totalRecords + "\n" + "ProcessedRecords :" + i.get() + "\n" + "progress :" + progressBigInt.intValue());
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }, executor));
        }
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        emitter.send("File processing complete. " + totalRecords + " records uploaded.");
        emitter.complete();
        executor.shutdown();
    }

    public HashMap<String, Object> getUsersByFilter(
            List<ColumnDefinition> columnDefinitions,
            int pageNumber,
            int pageSize,
            boolean isView,
            HttpServletRequest request) {
        Pageable pageable = PageRequest.of(pageNumber - 1, pageSize, utils.getJpaSort(columnDefinitions));
        BuildMultipleSpecification<User> buildSpecification = new BuildMultipleSpecification<>();
        buildSpecification.assign("AND");
        for (ColumnDefinition column : columnDefinitions) {
            buildSpecification.add(column);
        }
        Page<User> resultPage = userRepository.findAll(buildSpecification, pageable);
        HashMap<String, Object> resultMap = new HashMap<>();
        resultMap.put("data", resultPage.getContent());
        resultMap.put("count", resultPage.getTotalElements());
        resultMap.put("totalPages", resultPage.getTotalPages());
        return resultMap;
    }
}
