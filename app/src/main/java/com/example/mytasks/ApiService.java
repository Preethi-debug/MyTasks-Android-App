
package com.example.mytasks;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {

    @GET("todos?_limit=10")
    Call<List<Task>> getTasks();

    @POST("todos")
    Call<Task> createTask(@Body Task task);
}
