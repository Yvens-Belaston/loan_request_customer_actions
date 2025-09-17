package org.bonitasoft;
// mvn clean compile exec:java or mvn exec:java@init-processes
import java.nio.file.Files;
import java.time.LocalDateTime;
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
import java.io.*;

public class InstantiateProcesses {
	private static Logger logger = LoggerFactory.getLogger(InstantiateProcesses.class);

	public static void main(String[] args)
			throws LogoutException, LoginException, ProcessDefinitionNotFoundException,
			ProcessActivationException, ProcessExecutionException, IOException, ContractViolationException,
			UserTaskNotFoundException, FlowNodeExecutionException, UpdateException {
		logger.info("#####################");
		logger.info("Loan Request INIT!");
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
		
		ProcessAPI processApi = apiClient.getProcessAPI();
		long processDefinitionId = processApi.getProcessDefinitionId("Loan Request Handling", "1.0");
		logger.info("processDefinitionId " + processDefinitionId);

		List<HashMap<String, Serializable>> requests = requestList();
		List<HashMap<String, Serializable>> list = contractInputList(requests);
		logger.info("Input contract " + list.get(0));

		for (HashMap<String, Serializable> contractInput : list) {
			processApi.startProcessWithInputs(processDefinitionId, contractInput);
		}

		apiClient.logout();
	}

	public static HashMap<String, Serializable> createCustomer(String fn, String ln, String email, String phone,
			String city,
			String pc,
			String street) {
		HashMap<String, Serializable> map = new HashMap<>();
		map.put("firstname", fn);
		map.put("lastname", ln);
		map.put("email", email);
		map.put("phone", phone);
		map.put("city", city);
		map.put("postalCode", pc);
		map.put("street", street);
		return map;
	}

	public static HashMap<String, Serializable> createRequest(HashMap<String, Serializable> cust, Double amount,
			Integer term,
			String purpose,
			String status,
			Integer iScore,
			Integer eScore) {
		LocalDateTime now = LocalDateTime.now();
		HashMap<String, Serializable> map = new HashMap<>();
		map.put("customer", cust);
		map.put("amount", amount);
		map.put("termMonths", term);
		map.put("purpose", purpose);
		map.put("internalScore", null);
		map.put("externalSolvencyScore", null);
		map.put("createdAt", now);
		map.put("updatedAt", now);
		return map;
	}

	public static List<HashMap<String, Serializable>> requestList() {
		HashMap<String, Serializable> c1 = createCustomer("Alice", "Johnson", "alice.johnson@example.com",
				"111-222-3333",
				"New York", "10001", "123 Main St");
		HashMap<String, Serializable> c2 = createCustomer("Bob", "Miller", "bob.miller@example.com",
				"222-333-4444",
				"San Francisco", "94105", "456 Market St");
		HashMap<String, Serializable> c3 = createCustomer("Carla", "Smith", "carla.smith@example.com",
				"333-444-5555",
				"Chicago",
				"60601", "789 Lake Shore Dr");
		HashMap<String, Serializable> r1 = createRequest(c1, 15000d, 36, "Home improvement", "submitted", 720,
				680);
		HashMap<String, Serializable> r2 = createRequest(c2, 8000d, 24, "Car repair", "submitted", 690, 650);
		HashMap<String, Serializable> r3 = createRequest(c3, 25000d, 48, "Debt consolidation", "submitted", 700,
				700);
		return List.of(r1, r2, r3);
	}

	public static List<HashMap<String, Serializable>> customerList() {
		HashMap<String, Serializable> c1 = createCustomer("Alice", "Johnson", "alice.johnson@example.com",
				"111-222-3333",
				"New York", "10001", "123 Main St");
		HashMap<String, Serializable> c2 = createCustomer("Bob", "Miller", "bob.miller@example.com",
				"222-333-4444",
				"San Francisco", "94105", "456 Market St");
		HashMap<String, Serializable> c3 = createCustomer("Carla", "Smith", "carla.smith@example.com",
				"333-444-5555",
				"Chicago",
				"60601", "789 Lake Shore Dr");
		return List.of(c1, c2, c3);
	}

	public static List<HashMap<String, Serializable>> contractInputList(
			List<HashMap<String, Serializable>> requestList) throws IOException {

		List<HashMap<String, Serializable>> contractList = new ArrayList<>();
		List<FileInputValue> filesList = getDocuments();
		System.out.println("@@@@@: " + filesList.size());
		int fileIndex = 0;
		for (int i = 0; i < requestList.size(); i++) {
			HashMap<String, Serializable> r = requestList.get(i);
			HashMap<String, Serializable> contract = new HashMap<String, Serializable>();
			HashMap<String, Serializable> loanRequestInput = new HashMap<String, Serializable>();
			loanRequestInput.putAll(r);
			contract.put("loanRequestInput", loanRequestInput);
			List<FileInputValue> neededFiles = new ArrayList<>();
			int currentIdx = fileIndex;
			int nextIdx = fileIndex + 1;
			neededFiles.add(filesList.get(currentIdx));
			neededFiles.add(filesList.get(nextIdx));
			contract.put("attachmentsInput", (Serializable) neededFiles);
			contractList.add(contract);
			fileIndex += 2;
		}
		return contractList;
	}

	public static List<FileInputValue> getDocuments() throws IOException {
		List<File> files = new ArrayList<>(
				Arrays.asList(
						// Needs to be less than 1.5MB
						new File("./DOC_1.pdf"),
						new File("./DOC_2.pdf"),
						new File("./DOC_3.pdf"),
						new File("./DOC_4.pdf"),
						new File("./DOC_5.pdf"),
						new File("./DOC_6.pdf")));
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
