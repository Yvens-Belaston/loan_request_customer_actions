# Loan request
## Description
Project to init processes automatically mimicking an instantiation from a custom client (customer facing website for example)

## Init
This command init 3 different processes with each process representing a unique loan request.
```copy
mvn clean compile exec:java
```
or 
```copy
mvn exec:java@init-processes
```

## Update Document
Let's say that a customer need to update documents, this command would mimick a link sent to the customer for him to be able to update the documents.
It execute the _"Update documents"_ task using the bonita java API.
```copy
mvn exec:java@update-docs
```

## Related projects
- [UI Builder Frontend](https://github.com/Yvens-Belaston/Loan_Request_Client)
- [Server with bonita Studio](https://github.com/Yvens-Belaston/Loan_Request_Server)
