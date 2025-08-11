package com.moddynerd.firebaseproject.service;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import com.moddynerd.firebaseproject.exception.EmployeeNotFoundException;
import com.moddynerd.firebaseproject.model.Employee;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

@Service
public class EmployeeService {

    private static final String COLLECTION_NAME = "employees";

    private void validateEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
        if (!StringUtils.hasText(employee.getFirstName())) {
            throw new IllegalArgumentException("Employee first name is required");
        }
        if (!StringUtils.hasText(employee.getLastName())) {
            throw new IllegalArgumentException("Employee last name is required");
        }
        if (employee.getSalary() < 0) {
            throw new IllegalArgumentException("Salary cannot be negative");
        }
    }

    public String saveEmployee(Employee employee) throws ExecutionException, InterruptedException {
        
        validateEmployee(employee);
        
        Firestore dbFirestore = FirestoreClient.getFirestore();
        DocumentReference addedDocRef = dbFirestore.collection(COLLECTION_NAME).document();
        employee.setDocumentId(addedDocRef.getId());
        ApiFuture<WriteResult> collectionApiFuture = addedDocRef.set(employee);
        collectionApiFuture.get();

        return addedDocRef.getId();
    }


    public Employee getEmployeeDetails(String employeeId) throws ExecutionException, InterruptedException {
        if (!StringUtils.hasText(employeeId)) {
            throw new EmployeeNotFoundException("Employee ID cannot be empty");
        }

        Firestore dbFirestore = FirestoreClient.getFirestore();
        DocumentReference documentReference = dbFirestore.collection(COLLECTION_NAME).document(employeeId);
        ApiFuture<DocumentSnapshot> future = documentReference.get();
        DocumentSnapshot document = future.get();

        if (!document.exists()) {
            throw new EmployeeNotFoundException("Employee not found with ID: " + employeeId);
        }

        return document.toObject(Employee.class);
    }

    public List<Employee> getAllEmployees() throws ExecutionException, InterruptedException {
        Firestore dbFirestore = FirestoreClient.getFirestore();
        CollectionReference employeesCollection = dbFirestore.collection(COLLECTION_NAME);
        ApiFuture<QuerySnapshot> future = employeesCollection.get();
        QuerySnapshot querySnapshot = future.get();
        List<QueryDocumentSnapshot> documents = querySnapshot.getDocuments();

        List<Employee> employeeList = new ArrayList<>();
        for (QueryDocumentSnapshot document : documents) {
            employeeList.add(document.toObject(Employee.class));
        }
        return employeeList;
    }

    public Employee updateEmployee(String employeeId, Employee employee) throws ExecutionException, InterruptedException {
        getEmployeeDetails(employeeId);

        validateEmployee(employee);

        Firestore dbFirestore = FirestoreClient.getFirestore();
        DocumentReference documentReference = dbFirestore.collection(COLLECTION_NAME).document(employeeId);

        employee.setDocumentId(employeeId);

        ApiFuture<WriteResult> future = documentReference.set(employee, SetOptions.merge());
        future.get();

        return employee;
    }

    public void deleteEmployee(String employeeId) throws ExecutionException, InterruptedException {
        getEmployeeDetails(employeeId);

        Firestore dbFirestore = FirestoreClient.getFirestore();
        DocumentReference documentReference = dbFirestore.collection(COLLECTION_NAME).document(employeeId);
        ApiFuture<WriteResult> future = documentReference.delete();
        future.get();
    }

}
