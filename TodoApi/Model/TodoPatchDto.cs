namespace TodoApi.Models;

public class TodoPatchDto
{
    public int Id { get; set; }
    public bool IsCompleted { get; set; }
}