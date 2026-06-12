using Microsoft.EntityFrameworkCore;
using TodoApi.Models;


var builder = WebApplication.CreateBuilder(args);
builder.Services.AddDbContext<TodoDb>(opt => opt.UseInMemoryDatabase("TodoList"));
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddOpenApiDocument(config =>
{
    config.DocumentName = "TodoAPI";
    config.Title = "TodoAPI v1";
    config.Version = "v1";
});
var app = builder.Build();
if (app.Environment.IsDevelopment())
{
    app.UseOpenApi();
    app.UseSwaggerUi(config =>
    {
        config.DocumentTitle = "TodoAPI";
        config.Path = "/swagger";
        config.DocumentPath = "/swagger/{documentName}/swagger.json";
        config.DocExpansion = "list";
    });
}

var todos = app.MapGroup("/todos");

todos.MapGet("/", async (TodoDb db) => await db.Todos.ToListAsync());
todos.MapGet("/complete", async (TodoDb db) => 
await db.Todos.Where(t => t.IsCompleted).ToListAsync());

todos.MapGet("/{id}", async (int id, TodoDb db) => {
    var todo = await db.Todos.FindAsync(id);
    if (todo is null) {
        return Results.NotFound();
    }
    return Results.Ok(todo);
});

todos.MapPut("/", async (Todo todo, TodoDb db) => {
    var existingTodo = await db.Todos.FindAsync(todo.Id);

    if (existingTodo is null) 
    {
        db.Todos.Add(todo);
        await db.SaveChangesAsync();

        return Results.Created($"/todoitem/{todo.Id}", todo);
    }

    existingTodo.Name = todo.Name;
    existingTodo.IsCompleted = todo.IsCompleted;

    await db.SaveChangesAsync();
    return Results.NoContent();
});

todos.MapPatch("/", async (TodoPatchDto inputTodo, TodoDb db) =>
{
    var todo = await db.Todos.FindAsync(inputTodo.Id);

    if (todo is null) return Results.NotFound();

    todo.IsCompleted = inputTodo.IsCompleted;

    await db.SaveChangesAsync();

    return Results.NoContent();
});

todos.MapDelete("/{id}", async (int id, TodoDb db) => {
    if (await db.Todos.FindAsync(id) is Todo todo) 
    {
        db.Todos.Remove(todo);
        await db.SaveChangesAsync();
        return Results.NoContent();
    }

    return Results.NotFound();
});

// app.MapGet("/todoitems", async (TodoDb db) => await db.Todos.ToListAsync());
// app.MapGet("/todoitems/complete", async (TodoDb db) => 
// await db.Todos.Where(t => t.isCompleted).ToListAsync());
// app.MapGet("/todoitems/{id}", async (int id, TodoDb db) => 
//     db.Todos.FindAsync(id)
//         is Todo todo ?
//         Results.Ok(todo) :
//         Results.NotFound()
// );

// app.MapPut("/todoitems", async (Todo todo, TodoDb db) => {
//     var existingTodo = await db.Todos.FindAsync(todo.Id);

//     if (existingTodo is null) 
//     {
//         db.Todos.Add(todo);
//         await db.SaveChangesAsync();

//         return Results.Created($"/todoitem/{todo.Id}", todo);
//     }

//     existingTodo.name = todo.Name;
//     existingTodo.isCompleted = todo.IsCompleted;

//     await db.SaveChangesAsync();
//     return Results.NoContent();
// });

// app.MapPatch("/todoitems", async (TodoPatchDto inputTodo, TodoDb db) =>
// {
//     var todo = await db.Todos.FindAsync(inputTodo.Id);

//     if (todo is null) return Results.NotFound();

//     todo.IsComplete = inputTodo.IsComplete;

//     await db.SaveChangesAsync();

//     return Results.NoContent();
// });

// app.MapDelete("/todoitems/{id}", async (int id, TodoDb db) => {
//     if (await db.Todos.FindAsync(id) is Todo todo) 
//     {
//         db.Todos.Remove(todo);
//         await db.SaveChangesAsync();
//         return Results.NoContent();
//     }

//     return Results.NoFound();
// });

app.Run();
