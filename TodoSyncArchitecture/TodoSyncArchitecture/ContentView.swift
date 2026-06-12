//
//  ContentView.swift
//  TodoSyncArchitecture
//
//  Created by Sean Veal on 6/5/26.
//

import SwiftUI

struct ContentView: View {
    @State private var vm = TodoViewModel()
    @State private var showSheet: Bool = false
    
    var body: some View {
        NavigationStack {
            List {
                ForEach(vm.todos, id: \.self) { todo in
                    TodoView(todo: todo) { isCompleted, changedTodo in
                        Task {
                            await vm.markCompleted(isCompleted: isCompleted, todo: changedTodo)
                        }
                    }
                }
            }
            .sheet(isPresented: $showSheet, onDismiss: {
                Task {
                    await vm.resetData()
                }
            }, content: {
                TodoCreateView { todo in
                    Task {
                        await vm.createTodo(todo)
                    }
                }
                .presentationDetents([.height(480)])
                .cornerRadius(25)
            })
            .task {
                await vm.setUp()
            }
            .navigationTitle("Todo Sync")
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button {
                        showSheet = true
                    } label: {
                        Image(systemName: "plus")
                    }

                    
                }
            }
        }
    }
}

struct TodoCreateView: View {
    @Environment(\.dismiss) private var dismiss
    @State private var id: String = ""
    @State private var name: String = ""
    private var action: (TodoModel) -> Void
    init(action: @escaping (TodoModel) -> Void) {
        self.action = action
    }
    
    var body: some View {
        VStack(spacing: 18) {
            TextField("ID", text: $id)
                .keyboardType(.numberPad)
            TextField("Name", text: $name)
                .keyboardType(.asciiCapable)
            Button {
                action(TodoModel(id: Int(id) ?? -1, name: name, isCompleted: false))
                dismiss()
            } label: {
                Text("Submit")
                    .foregroundStyle(.white)
                    .padding(5)
                    .frame(maxWidth: .infinity)
                    .background {
                        RoundedRectangle(cornerRadius: 15)
                            .fill(.blue)
                    }
            }

        }
        .padding(12)
    }
}

struct TodoView: View {
    let todo: TodoModel
    @State private var isCompleted: Bool
    var onCompleted: (_ isCompleted: Bool, _ todo: TodoModel) -> Void
    
    init(todo: TodoModel, onCompleted: @escaping (_ isCompleted: Bool, _ todo: TodoModel) -> Void) {
        self.todo = todo
        self.isCompleted = todo.isCompleted
        self.onCompleted = onCompleted
    }
    
    var body: some View {
        Toggle(isOn: $isCompleted) {
            if isCompleted {
                Text("\(todo.id)")
                    .strikethrough()
                Text(todo.name)
                    .strikethrough()
            } else {
                Text("\(todo.id)")
                Text(todo.name)
            }
        }
        .toggleStyle(.checkBoxToggleStyle)
        .onChange(of: isCompleted) { _, newValue in
            onCompleted(newValue, todo)
        }
    }
}
#Preview {
    ContentView()
}
