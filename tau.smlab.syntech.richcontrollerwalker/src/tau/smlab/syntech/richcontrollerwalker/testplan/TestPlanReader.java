package tau.smlab.syntech.richcontrollerwalker.testplan;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import org.eclipse.core.runtime.CoreException;

import net.sf.javabdd.BDD;
import tau.smlab.syntech.richcontrollerwalker.ExpressionHelper;


public class TestPlanReader{
	
	
	public static Map<String, Object> loadPlan(String path) throws IOException {

		Path testPath = Path.of(path);
		String result = Files.readString(testPath);
		return Json.asObject(Json.parse(result), null);
	}
	
	public static List<Map<String,Object>> getTests(Map<String, Object> plan){
		List<Object> testList = Json.asArray(plan.get("tests"), "tests");
		ArrayList<Map<String, Object>> result = new ArrayList();
		
		for(Object element: testList) {
			result.add(Json.asObject(element, "test"));
		}
		
		return result; 
	}
	
	public static BDD toBDD(String expression) throws IOException, CoreException {
		return ExpressionHelper.getBddFromExpression(expression);
	}
	
	public static String buildExpression(Map<String,String> input) {
		StringBuilder result = new StringBuilder();
	
		for(String element : input.keySet()) {
			if(result.length() > 0) {
				result.append(" & ");
			}
			result.append(element).append(" = ").append(input.get(element));
		}
		
		return result.toString(); 
	}
	
	public static List<String> traceToExpression(Map<String, Object> test){
		ArrayList<String> result = new ArrayList();
		
		for(Map<String, String> element : TestUtil.trace(test)) {
			result.add(buildExpression(element));
		}
		
		return result;
	}
	
	public static boolean hasTrace(Map<String,Object> test) {
		List<Map<String,String>> result = TestUtil.trace(test);
		
		return !result.isEmpty();
	}
	
	public static String getName(Map<String, Object> test) {
		return TestUtil.optionalName(test, "no name");
	}
	
	public static List<String> getBreakpointExpressions(Map<String, Object> test){
		String kind = TestUtil.requiredString(test, "kind");
		ArrayList<String> result = new ArrayList<>();
		
		if(kind.equals("exclusion")){
			Map<String,String> forbidden = TestUtil.stringMap(test.get("forbidden"));
			if(!forbidden.isEmpty()) {
				result.add(buildExpression(forbidden));
			}
		}else if(kind.equals("invariant")) {
			Map<String,String> condition = TestUtil.stringMap(test.get("condition"));
			result.addAll(condition.entrySet().stream().map(element -> buildExpression(Map.of(element.getKey(), flip(element.getValue())))).toList());
		}else if(kind.equals("always_implication")) {
			Map<String,String> when = TestUtil.stringMap(test.get("when"));
			Map<String,String> then = TestUtil.stringMap(test.get("then"));
			
			String prefix = when.isEmpty() ? "" : buildExpression(when) + " & ";
			result.addAll(then.entrySet().stream().map(element -> prefix + buildExpression(Map.of(element.getKey(), flip(element.getValue())))).toList());
		}else if(kind.equals("mutual_exclusion")) {
			result.addAll(bothTrue(TestUtil.stringList(test.get("variables"), "variables")));
		}else if(kind.equals("one_hot")) {
			List<String> variables = TestUtil.stringList(test.get("variables"), "variables");
			
			if(!variables.isEmpty()) {
				result.addAll(bothTrue(variables));
				result.add(variables.stream().map(element -> element + " = false").collect(Collectors.joining(" & ")));
			}
		}
		
		return result;
	}
	
	private static String flip(String value) {
		if(value.equals("false")) {
			return "true";
		}else if(value.equals("true")){
			return "false";
		}else {
			throw new IllegalArgumentException("Only true/false supported: " + value);
		}
		
	}
	
	private static List<String> bothTrue(List<String>input){
		ArrayList<String> result = new ArrayList<>();
		
		for(int i = 0; i<input.size(); i++) {
			for(int j = i+1; j<input.size(); j++) {
				Map<String, String> variables = new HashMap<>();
				variables.put(input.get(i), "true");
				variables.put(input.get(j), "true");
				result.add(buildExpression(variables));
			}
		}
		
		return result; 
	}
	
	
	
	
	public static void main(String[]args) throws IOException, CoreException {
		
		Map<String, Object> result = loadPlan("C:/Users/amirs/OneDrive/Desktop/Bachelorarbeit/TestDSL/SpectraAssistSkill-D238/controller_tests/examples/traffic_e2_new_kinds_plan.json");
		List<Map<String,Object>> testList = getTests(result);
		
		for (Map<String, Object> test : testList) {
			System.out.println(TestUtil.optionalName(test, "no name"));
			System.out.println(TestUtil.requiredString(test, "kind"));
			System.out.println(TestUtil.stringValue(test.get("mode"), "trace"));
			System.out.println(TestUtil.trace(test).toString());
			
			System.out.println(hasTrace(test));
			System.out.println(traceToExpression(test));
			System.out.println();
			System.out.println(getBreakpointExpressions(test) + "\n");
			
		}
		
	}
		
	

}
