package org.bonitasoft;
// mvn exec:java@update-docs
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import org.bonitasoft.engine.api.APIClient;
import org.bonitasoft.engine.api.ApiAccessType;
import org.bonitasoft.engine.api.ProcessAPI;
import org.bonitasoft.engine.bpm.contract.ContractViolationException;
import org.bonitasoft.engine.bpm.contract.FileInputValue;
import org.bonitasoft.engine.bpm.flownode.FlowNodeExecutionException;
import org.bonitasoft.engine.bpm.flownode.HumanTaskInstance;
import org.bonitasoft.engine.bpm.flownode.UserTaskNotFoundException;
import org.bonitasoft.engine.bpm.process.ProcessActivationException;
import org.bonitasoft.engine.bpm.process.ProcessDefinitionNotFoundException;
import org.bonitasoft.engine.bpm.process.ProcessExecutionException;
import org.bonitasoft.engine.exception.UpdateException;
import org.bonitasoft.engine.util.APITypeManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.bonitasoft.engine.platform.LoginException;
import org.bonitasoft.engine.platform.LogoutException;
import org.bonitasoft.engine.session.APISession;

import java.io.*;

public class UpdateDocumentsTask {
	private static Logger logger = LoggerFactory.getLogger(UpdateDocumentsTask.class);

	public static void main(String[] args)
			throws LogoutException, LoginException, ProcessDefinitionNotFoundException,
			ProcessActivationException, ProcessExecutionException, IOException, ContractViolationException,
			UserTaskNotFoundException, FlowNodeExecutionException, UpdateException {
		logger.info("#####################");
		logger.info("Loan Request UPDATE!");
		logger.info("#####################");
		HashMap<String, String> settings = new HashMap<String, String>();
		String bonitaUrl = "http://localhost:31805";
		settings.put("server.url", bonitaUrl);
		settings.put("application.name", "bonita");

		settings.put("basicAuthentication.active", "true");
		settings.put("basicAuthentication.username", "http-api");
		settings.put("basicAuthentication.password", "h11p-@p1");

		APITypeManager.setAPITypeAndParams((ApiAccessType.HTTP), settings);
		APIClient apiClient = new APIClient();
		// Login to running Bonita Engine
		apiClient.login("walter.bates", "bpm");
		APISession session = apiClient.getSession();
		ProcessAPI processApi = apiClient.getProcessAPI();

		updateDocument(12061, processApi, session.getUserId());

		apiClient.logout();
	}


	public static void updateDocument(long processId, ProcessAPI processApi, long connectedUserId) throws IOException,
			ProcessDefinitionNotFoundException, ProcessActivationException, ProcessExecutionException,
			ContractViolationException, UserTaskNotFoundException, FlowNodeExecutionException, UpdateException {
		String UPDATE_DOCUMENT_TASK_NAME = "Update documents";
		List<FileInputValue> attachmentsDocumentInput = getUpdatedDocuments();
		HashMap<String, Serializable> contract = new HashMap<>();
		contract.put("attachmentsDocumentInput", (Serializable) attachmentsDocumentInput);
		List<HumanTaskInstance> taskInstances = processApi.getHumanTaskInstances(processId, UPDATE_DOCUMENT_TASK_NAME,
				0, 1);
		long userTaskInstanceId = 0;
		for (HumanTaskInstance task : taskInstances) {
			if (task.getName().equals(UPDATE_DOCUMENT_TASK_NAME)) {
				logger.info("Task name: " + task.getName() + " "  + "  ID: " + task.getId());
				userTaskInstanceId = task.getId();
			};
		}
		logger.info("userTaskInstanceId " + userTaskInstanceId);
		processApi.assignAndExecuteUserTask(connectedUserId, userTaskInstanceId,
				contract);
	}

	public static List<FileInputValue> getUpdatedDocuments() throws IOException {
		List<File> files = new ArrayList<>(
				Arrays.asList(
						// Needs to be less than 1.5MB
						new File("./DOC_UPDATED_1.pdf"),
						new File("./DOC_UPDATED_2.pdf")));
		List<FileInputValue> fileList = new ArrayList<>();

		files.forEach(file -> {
			try {
				String fileName = file.getName();
				byte[] fileBytes = Files.readAllBytes(file.toPath());
				String filemimeType = Files.probeContentType(file.toPath()); // Gives "application/pdf";

				FileInputValue fileInput = new FileInputValue(fileName,
						filemimeType,
						fileBytes);
				fileList.add(fileInput);
			} catch (IOException e) {
				logger.warn("LOGGER ERROR: " + e.getMessage());
				e.printStackTrace();
			}
		});

		return fileList;
	}
}
