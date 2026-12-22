package com.grzegorzpanasiuk.web;

record AddTaskRequest(String description) {
    AddTaskRequest {
        description = description == null ? "" : description.trim();
    }
}
