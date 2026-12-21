package com.grzegorzpanasiuk.web;

import com.grzegorzpanasiuk.core.DescriptionError;

record ValidationError(String field, DescriptionError code) {
}
