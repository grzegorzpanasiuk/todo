package com.grzegorzpanasiuk.web;

import com.grzegorzpanasiuk.core.Category;

record TaskResponse(int id, String description, boolean done, Category category) {}
