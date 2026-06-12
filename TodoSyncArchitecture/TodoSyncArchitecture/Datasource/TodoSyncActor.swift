//
//  TodoSyncActor.swift
//  TodoSyncArchitecture
//
//  Created by Sean Veal on 6/5/26.
//

import Foundation

protocol RemoteDatasource: Actor, TodoDatasource {}

actor TodoSyncActor: RemoteDatasource {
    private let client: UrlClient
    private let path = "todos"
    
    init(client: UrlClient = RestClient()) {
        self.client = client
    }
    
    func create(todo: TodoModel) async throws {
        let response = try await client.makeCall(method: .PUT, path: path, decode: TodoModel.self, requestObject: todo)
        print("Created: \(response)")
    }
    
    func update(todo: TodoModel) async throws {
        let request = TodoPatchRequest(id: todo.id, isCompleted: todo.isCompleted)
        let _ = try await client.makeCall(method: .PATCH, path: path, decode: TodoModel.self, requestObject: request)
    }
    
    func delete(todo: TodoModel) async throws {
        let _ = try await client.makeCall(method: .DELETE, path: path.appending("\(todo.id)"), decode: TodoModel.self, requestObject: todo.id)
    }
    
    func read() async throws -> [TodoModel] {
        do {
            return try await client.makeCall(method: .GET, path: path, decode: [TodoModel].self, requestObject: nil).responseObject ?? []
        } catch {
            print("Error: \(error)")
            throw error
        }
    }
}
