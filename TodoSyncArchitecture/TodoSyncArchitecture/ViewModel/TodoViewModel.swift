//
//  TodoViewModel.swift
//  TodoSyncArchitecture
//
//  Created by Sean Veal on 6/5/26.
//

import Foundation

@Observable
final class TodoViewModel {
    private(set) var todos: [TodoModel] = []
    private let dataManager: TodoDataManager
    
    init() {
        do {
            self.dataManager = TodoDataManager(localDatasource: try TodoLocalDatasource(), remoteDatasource: TodoSyncActor())
        } catch {
            fatalError("Can't initialize local datasource")
        }
    }
    
    func setUp() async {
        do {
            try? await dataManager.initialize()
            todos = try await dataManager.readLocally()
        } catch {
            print("Failed to initialize: \(error)")
        }
    }
    
    func resetData() async {
        do {
            todos = try await dataManager.readLocally()
        } catch {
            print("Error Reseting: \(error)")
        }
    }
    
    func createTodo(_ todo: TodoModel) async  {
        do {
            try await dataManager.create(todo: todo)
        } catch {
            print("Error Creating: \(error)")
        }
    }
    
    func markCompleted(isCompleted: Bool, todo: TodoModel) async {
        var updatedTodo = TodoModel(id: todo.id, name: todo.name, isCompleted: isCompleted)
        do {
            try await dataManager.markAsCompleted(todo: updatedTodo)
        } catch {
            print("Error Marking Completed: \(error)")
        }
    }
}
