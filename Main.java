import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.*;

public class KarachiComplaintSystem extends Application {

    class Complaint {
        String id, name, area, type, severity, time;

        Complaint(String id, String name, String area, String type, String severity, String time) {
            this.id = id; this.name = name; this.area = area; this.type = type; this.severity = severity; this.time = time;
        }

        int getPriority() {
            switch(severity.toLowerCase()) {
                case "critical": return 1;
                case "high": return 2;
                case "medium": return 3;
                case "low": return 4;
                default: return 5;
            }
        }

        public String toString() { return "["+id+"] "+name+" | "+area+" | "+type+" | "+severity+" | "+time; }
    }

    class Node { Complaint data; Node next; Node(Complaint c){ data=c;} }
    class LinkedList { Node head;
        void add(Complaint c){ Node n=new Node(c); if(head==null) head=n; else { Node t=head; while(t.next!=null)t=t.next; t.next=n; } }
        Complaint search(String id){ Node t=head; while(t!=null){ if(t.data.id.equals(id)) return t.data; t=t.next;} return null;}
        List<Complaint> getAll(){ List<Complaint> l=new ArrayList<>(); Node t=head; while(t!=null){ l.add(t.data); t=t.next;} return l;}
    }

    class HashTable {
        Complaint[] table = new Complaint[100];
        int hash(String k){ return Math.abs(k.hashCode())%table.length; }
        boolean insert(Complaint c){ int i=hash(c.id); if(table[i]!=null) return false; table[i]=c; return true;}
        Complaint search(String id){ return table[hash(id)];}
    }

    class PriorityQueueHeap{
        Complaint[] heap = new Complaint[100]; int size=0;
        void swap(int a,int b){ Complaint t=heap[a]; heap[a]=heap[b]; heap[b]=t;}
        void push(Complaint c){ heap[++size]=c; int i=size; while(i>1 && heap[i].getPriority()<heap[i/2].getPriority()){ swap(i,i/2); i/=2;} }
        Complaint pop(){ if(size==0) return null; Complaint top=heap[1]; heap[1]=heap[size--]; int i=1; while(i*2<=size){ int ch=i*2; if(ch+1<=size && heap[ch+1].getPriority()<heap[ch].getPriority()) ch++; if(heap[i].getPriority()<heap[ch].getPriority()) break; swap(i,ch); i=ch;} return top;}
        List<Complaint> getAll(){ List<Complaint> l=new ArrayList<>(); for(int i=1;i<=size;i++) l.add(heap[i]); return l;}
    }

    class QueueDS{ int f=0,r=0; String[] arr=new String[100]; void enqueue(String id){ arr[r++]=id;} String dequeue(){ if(f==r) return null; return arr[f++];} List<String> getAll(){ List<String> l=new ArrayList<>(); for(int i=f;i<r;i++) l.add(arr[i]); return l;}}

    class StackDS{ String[] arr=new String[100]; int top=-1; void push(String s){ arr[++top]=s;} String pop(){ if(top==-1)return null; return arr[top--];} }

    LinkedList list=new LinkedList();
    HashTable ht=new HashTable();
    PriorityQueueHeap heap=new PriorityQueueHeap();
    QueueDS q=new QueueDS();
    StackDS undo=new StackDS();
    ObservableList<Complaint> tableData=FXCollections.observableArrayList();

    TableView<Complaint> table=new TableView<>();

    @Override
    public void start(Stage stage){
        TabPane tabs=new TabPane();

        Tab addTab=new Tab("Add Complaint");
        GridPane gp=new GridPane(); gp.setVgap(5); gp.setHgap(5);
        TextField idf=new TextField(), namef=new TextField(), areaf=new TextField(), typef=new TextField(), sevf=new TextField(), timef=new TextField();
        Button addBtn=new Button("Add");
        gp.add(new Label("ID:"),0,0); gp.add(idf,1,0);
        gp.add(new Label("Name:"),0,1); gp.add(namef,1,1);
        gp.add(new Label("Area:"),0,2); gp.add(areaf,1,2);
        gp.add(new Label("Type:"),0,3); gp.add(typef,1,3);
        gp.add(new Label("Severity:"),0,4); gp.add(sevf,1,4);
        gp.add(new Label("Time:"),0,5); gp.add(timef,1,5);
        gp.add(addBtn,1,6);
        addTab.setContent(gp);

        addBtn.setOnAction(e->{
            Complaint c=new Complaint(idf.getText(),namef.getText(),areaf.getText(),typef.getText(),sevf.getText(),timef.getText());
            if(!ht.insert(c)) { showAlert("Duplicate Complaint"); return;}
            list.add(c); tableData.add(c); undo.push("ADD:"+c.id); clearFields(idf,namef,areaf,typef,sevf,timef);
        });

        Tab searchTab=new Tab("Search");
        VBox sv=new VBox(5); TextField searchf=new TextField(); Button searchBtn=new Button("Search"); Label res=new Label();
        sv.getChildren().addAll(new Label("Enter Complaint ID:"),searchf,searchBtn,res);
        searchBtn.setOnAction(e->{
            Complaint c=ht.search(searchf.getText());
            res.setText(c!=null?c.toString():"Not Found");
        });
        searchTab.setContent(sv);

        Tab viewTab=new Tab("All Complaints");
        table.setItems(tableData);
        TableColumn<Complaint,String> col1=new TableColumn<>("ID"); col1.setCellValueFactory(d->new javafx.beans.property.SimpleStringProperty(d.getValue().id));
        TableColumn<Complaint,String> col2=new TableColumn<>("Name"); col2.setCellValueFactory(d->new javafx.beans.property.SimpleStringProperty(d.getValue().name));
        TableColumn<Complaint,String> col3=new TableColumn<>("Area"); col3.setCellValueFactory(d->new javafx.beans.property.SimpleStringProperty(d.getValue().area));
        TableColumn<Complaint,String> col4=new TableColumn<>("Type"); col4.setCellValueFactory(d->new javafx.beans.property.SimpleStringProperty(d.getValue().type));
        TableColumn<Complaint,String> col5=new TableColumn<>("Severity"); col5.setCellValueFactory(d->new javafx.beans.property.SimpleStringProperty(d.getValue().severity));
        TableColumn<Complaint,String> col6=new TableColumn<>("Time"); col6.setCellValueFactory(d->new javafx.beans.property.SimpleStringProperty(d.getValue().time));
        table.getColumns().addAll(col1,col2,col3,col4,col5,col6);
        viewTab.setContent(table);

        Tab heapTab=new Tab("Priority Queue");
        VBox hv=new VBox(5); Button addHeap=new Button("Push Selected"), popHeap=new Button("Pop Urgent"); ListView<String> hl=new ListView<>();
        hv.getChildren().addAll(addHeap,popHeap,hl);
        addHeap.setOnAction(e->{ Complaint c=table.getSelectionModel().getSelectedItem(); if(c!=null){ heap.push(c); updateHeapList(hl); }});
        popHeap.setOnAction(e->{ Complaint c=heap.pop(); showAlert("Popped: "+c); updateHeapList(hl); });
        heapTab.setContent(hv);

        Tab queueTab=new Tab("Processing Queue");
        VBox qv=new VBox(5); TextField qf=new TextField(); Button eq=new Button("Enqueue"), dq=new Button("Dequeue"); ListView<String> ql=new ListView<>();
        qv.getChildren().addAll(new Label("Enter ID:"),qf,eq,dq,ql);
        eq.setOnAction(e->{ q.enqueue(qf.getText()); updateQueueList(ql); });
        dq.setOnAction(e->{ String s=q.dequeue(); showAlert("Dequeued: "+s); updateQueueList(ql); });
        queueTab.setContent(qv);

        Tab undoTab=new Tab("Undo");
        VBox uv=new VBox(5); Button undoBtn=new Button("Undo Last"); undoTab.setContent(uv); uv.getChildren().add(undoBtn);
        undoBtn.setOnAction(e->{ String a=undo.pop(); showAlert(a==null?"Nothing to Undo":a); });

        tabs.getTabs().addAll(addTab,searchTab,viewTab,heapTab,queueTab,undoTab);

        stage.setScene(new Scene(tabs,600,400)); stage.setTitle("Karachi Complaint System"); stage.show();
    }

    void clearFields(TextField... f){ for(TextField t:f) t.clear(); }
    void showAlert(String msg){ Alert a=new Alert(Alert.AlertType.INFORMATION,msg); a.showAndWait();}
    void updateHeapList(ListView<String> l){ l.getItems().clear(); for(Complaint c:heap.getAll()) l.getItems().add(c.toString()); }
    void updateQueueList(ListView<String> l){ l.getItems().clear(); for(String s:q.getAll()) l.getItems().add(s); }

    public static void main(String[] args) { launch(); }
}
