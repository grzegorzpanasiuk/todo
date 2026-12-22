package com.grzegorzpanasiuk.web;

import java.util.List;

record ErrorResponse(int status, List<ValidationError> errors) {
}
